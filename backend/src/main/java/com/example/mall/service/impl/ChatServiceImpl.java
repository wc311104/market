package com.example.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mall.dto.PageDTO;
import com.example.mall.entity.ChatMessage;
import com.example.mall.mapper.ChatMessageMapper;
import com.example.mall.service.ChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ChatServiceImpl extends ServiceImpl<ChatMessageMapper, ChatMessage> implements ChatService {

    @Override
    public void saveMessage(ChatMessage message) {
        message.setIsRead(0);
        save(message);
    }

    @Override
    public List<ChatMessage> getSessionMessages(String sessionId, Long userId, Long adminId) {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getSessionId, sessionId);
        wrapper.orderByAsc(ChatMessage::getCreateTime);
        List<ChatMessage> messages = list(wrapper);

        LambdaQueryWrapper<ChatMessage> updateWrapper = new LambdaQueryWrapper<>();
        updateWrapper.eq(ChatMessage::getSessionId, sessionId);
        if (userId != null) {
            updateWrapper.eq(ChatMessage::getReceiverId, userId);
        }
        if (adminId != null) {
            updateWrapper.eq(ChatMessage::getReceiverId, adminId);
        }
        updateWrapper.eq(ChatMessage::getIsRead, 0);
        ChatMessage update = new ChatMessage();
        update.setIsRead(1);
        update(update, updateWrapper);

        return messages;
    }

    @Override
    public IPage<ChatMessage> getMessagePage(PageDTO pageDTO, String sessionId) {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        if (sessionId != null) {
            wrapper.eq(ChatMessage::getSessionId, sessionId);
        }
        wrapper.orderByDesc(ChatMessage::getCreateTime);
        return page(new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize()), wrapper);
    }

    @Override
    public List<String> getUserSessionList(Long userId) {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getSenderId, userId)
                .or().eq(ChatMessage::getReceiverId, userId);
        wrapper.groupBy(ChatMessage::getSessionId);
        wrapper.orderByDesc(ChatMessage::getCreateTime);
        List<ChatMessage> messages = list(wrapper);
        return messages.stream()
                .map(ChatMessage::getSessionId)
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getAdminSessionList() {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.groupBy(ChatMessage::getSessionId);
        wrapper.orderByDesc(ChatMessage::getCreateTime);
        List<ChatMessage> messages = list(wrapper);
        return messages.stream()
                .map(ChatMessage::getSessionId)
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    public void markAsRead(String sessionId, String receiverType) {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getSessionId, sessionId)
                .eq(ChatMessage::getIsRead, 0);
        if ("user".equals(receiverType)) {
            wrapper.eq(ChatMessage::getSenderType, "admin");
        } else if ("admin".equals(receiverType)) {
            wrapper.eq(ChatMessage::getSenderType, "user");
        }
        ChatMessage update = new ChatMessage();
        update.setIsRead(1);
        update(update, wrapper);
    }

    @Override
    public void sendAdminMessage(Long userId, String content) {
        ChatMessage message = new ChatMessage();
        message.setSenderId(1L);
        message.setReceiverId(userId);
        message.setSenderType("admin");
        message.setMessageType("text");
        message.setContent(content);
        message.setSessionId("admin_" + userId);
        saveMessage(message);
    }

    @Override
    public void sendUserMessage(Long userId, Long adminId, String content) {
        ChatMessage message = new ChatMessage();
        message.setSenderId(userId);
        message.setReceiverId(adminId);
        message.setSenderType("user");
        message.setMessageType("text");
        message.setContent(content);
        message.setSessionId("admin_" + userId);
        saveMessage(message);
    }

    @Override
    public Integer getUnreadCount(String sessionId, String receiverType) {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getSessionId, sessionId)
                .eq(ChatMessage::getIsRead, 0);
        if ("user".equals(receiverType)) {
            wrapper.eq(ChatMessage::getSenderType, "admin");
        } else if ("admin".equals(receiverType)) {
            wrapper.eq(ChatMessage::getSenderType, "user");
        }
        return (int) count(wrapper);
    }
}
