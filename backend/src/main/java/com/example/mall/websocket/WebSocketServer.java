package com.example.mall.websocket;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.example.mall.utils.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Component
@ServerEndpoint("/ws/{token}")
public class WebSocketServer {

    private static final ConcurrentHashMap<Long, Session> SESSION_POOL = new ConcurrentHashMap<>();
    private static final AtomicInteger ONLINE_COUNT = new AtomicInteger(0);

    private static JwtUtil jwtUtil;

    @Autowired
    public void setJwtUtil(JwtUtil jwtUtil) {
        WebSocketServer.jwtUtil = jwtUtil;
    }

    @OnOpen
    public void onOpen(Session session, @PathParam("token") String token) {
        if (StrUtil.isBlank(token)) {
            closeSession(session, "Token不能为空");
            return;
        }

        Long userId = jwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            closeSession(session, "Token无效");
            return;
        }

        if (SESSION_POOL.containsKey(userId)) {
            Session oldSession = SESSION_POOL.get(userId);
            closeSession(oldSession, "您已在其他地方登录");
        }

        SESSION_POOL.put(userId, session);
        ONLINE_COUNT.incrementAndGet();
        log.info("用户[{}]连接成功，当前在线人数: {}", userId, ONLINE_COUNT.get());

        sendMessage(userId, "连接成功，欢迎使用AI智能商城！");
    }

    @OnClose
    public void onClose(Session session) {
        Long userId = findUserIdBySession(session);
        if (userId != null) {
            SESSION_POOL.remove(userId);
            ONLINE_COUNT.decrementAndGet();
            log.info("用户[{}]断开连接，当前在线人数: {}", userId, ONLINE_COUNT.get());
        }
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        Long userId = findUserIdBySession(session);
        if (userId == null) {
            return;
        }

        log.info("收到用户[{}]消息: {}", userId, message);

        try {
            JSONObject json = JSON.parseObject(message);
            String type = json.getString("type");
            String content = json.getString("content");

            switch (type) {
                case "heartbeat":
                    sendMessage(userId, "pong");
                    break;
                case "message":
                    sendMessage(userId, "已收到消息: " + content);
                    break;
                default:
                    sendMessage(userId, "未知消息类型");
            }
        } catch (Exception e) {
            log.error("处理WebSocket消息失败", e);
            sendMessage(userId, "消息格式错误");
        }
    }

    @OnError
    public void onError(Session session, Throwable error) {
        Long userId = findUserIdBySession(session);
        log.error("用户[{}]WebSocket发生错误: {}", userId, error.getMessage(), error);
    }

    public static void sendMessage(Long userId, String message) {
        Session session = SESSION_POOL.get(userId);
        if (session != null && session.isOpen()) {
            try {
                session.getBasicRemote().sendText(message);
            } catch (IOException e) {
                log.error("发送消息给用户[{}]失败: {}", userId, e.getMessage());
            }
        }
    }

    public static void sendMessageToAll(String message) {
        SESSION_POOL.forEach((userId, session) -> {
            if (session.isOpen()) {
                try {
                    session.getBasicRemote().sendText(message);
                } catch (IOException e) {
                    log.error("广播消息给用户[{}]失败: {}", userId, e.getMessage());
                }
            }
        });
    }

    public static int getOnlineCount() {
        return ONLINE_COUNT.get();
    }

    private Long findUserIdBySession(Session session) {
        for (ConcurrentHashMap.Entry<Long, Session> entry : SESSION_POOL.entrySet()) {
            if (entry.getValue().equals(session)) {
                return entry.getKey();
            }
        }
        return null;
    }

    private void closeSession(Session session, String reason) {
        try {
            session.close(new CloseReason(CloseReason.CloseCodes.NORMAL_CLOSURE, reason));
        } catch (IOException e) {
            log.error("关闭会话失败: {}", e.getMessage());
        }
    }
}
