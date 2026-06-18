package com.example.mall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.mall.dto.PageDTO;
import com.example.mall.entity.ChatMessage;

import java.util.List;

public interface ChatService extends IService<ChatMessage> {

    void saveMessage(ChatMessage message);

    List<ChatMessage> getSessionMessages(String sessionId, Long userId, Long adminId);

    IPage<ChatMessage> getMessagePage(PageDTO pageDTO, String sessionId);

    List<String> getUserSessionList(Long userId);

    List<String> getAdminSessionList();

    void markAsRead(String sessionId, String receiverType);

    void sendAdminMessage(Long userId, String content);

    void sendUserMessage(Long userId, Long adminId, String content);

    Integer getUnreadCount(String sessionId, String receiverType);
}
