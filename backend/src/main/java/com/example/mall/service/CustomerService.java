package com.example.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.mall.common.BizException;
import com.example.mall.entity.CsConversation;
import com.example.mall.entity.CsMessage;
import com.example.mall.entity.Merchant;
import com.example.mall.mapper.CsConversationMapper;
import com.example.mall.mapper.CsMessageMapper;
import com.example.mall.mapper.MerchantMapper;
import com.example.mall.utils.AuthContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class CustomerService {

    @Autowired
    private CsConversationMapper conversationMapper;

    @Autowired
    private CsMessageMapper messageMapper;

    @Autowired
    private MerchantMapper merchantMapper;

    @Transactional(rollbackFor = Exception.class)
    public CsConversation send(Map<String, Object> body) {
        Long senderId = AuthContext.getUserId();
        String role = normalizedRole();
        String username = AuthContext.getUsername();
        String content = stringValue(body.get("content"));
        if (content.trim().isEmpty()) {
            throw new BizException("message content is required");
        }

        Long conversationId = longValue(body.get("conversationId"));
        Long merchantId = longValue(body.get("merchantId"));
        CsConversation conversation = findConversation(role, senderId, conversationId, merchantId);
        if (conversation == null) {
            conversation = new CsConversation();
            conversation.setStatus(1);
            if ("USER".equals(role)) {
                conversation.setUserId(senderId);
                conversation.setUserName(username);
                conversation.setMerchantId(merchantId);
                if (merchantId != null) {
                    Merchant merchant = merchantMapper.selectById(merchantId);
                    conversation.setMerchantName(merchant == null ? null : merchant.getStoreName());
                }
            } else if ("MERCHANT".equals(role)) {
                conversation.setMerchantId(senderId);
                conversation.setMerchantName(username);
            }
            conversationMapper.insert(conversation);
        }

        CsMessage message = new CsMessage();
        message.setConversationId(conversation.getId());
        message.setSenderId(senderId);
        message.setSenderRole(role);
        message.setSenderName(username);
        message.setContent(content);
        message.setMessageType(stringValue(body.get("messageType")).trim().isEmpty() ? "text" : stringValue(body.get("messageType")));
        message.setReadStatus(0);
        messageMapper.insert(message);

        conversation.setLastMessage(content.length() > 120 ? content.substring(0, 120) : content);
        conversation.setLastMessageTime(LocalDateTime.now());
        conversationMapper.updateById(conversation);
        return conversation;
    }

    public List<CsConversation> conversations() {
        Long userId = AuthContext.getUserId();
        String role = normalizedRole();
        LambdaQueryWrapper<CsConversation> wrapper = new LambdaQueryWrapper<CsConversation>()
                .orderByDesc(CsConversation::getLastMessageTime)
                .orderByDesc(CsConversation::getCreateTime);
        if ("USER".equals(role)) {
            wrapper.eq(CsConversation::getUserId, userId);
        } else if ("MERCHANT".equals(role)) {
            wrapper.eq(CsConversation::getMerchantId, userId);
        }
        return conversationMapper.selectList(wrapper);
    }

    public List<CsMessage> messages(Long conversationId) {
        CsConversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null) {
            throw new BizException("conversation not found");
        }
        String role = normalizedRole();
        Long userId = AuthContext.getUserId();
        if ("USER".equals(role) && !userId.equals(conversation.getUserId())) {
            throw new BizException("forbidden");
        }
        if ("MERCHANT".equals(role) && !userId.equals(conversation.getMerchantId())) {
            throw new BizException("forbidden");
        }
        return messageMapper.selectList(new LambdaQueryWrapper<CsMessage>()
                .eq(CsMessage::getConversationId, conversationId)
                .orderByAsc(CsMessage::getCreateTime));
    }

    private CsConversation findConversation(String role, Long senderId, Long conversationId, Long merchantId) {
        if (conversationId != null) {
            return conversationMapper.selectById(conversationId);
        }
        LambdaQueryWrapper<CsConversation> wrapper = new LambdaQueryWrapper<CsConversation>().eq(CsConversation::getStatus, 1);
        if ("USER".equals(role)) {
            wrapper.eq(CsConversation::getUserId, senderId);
            if (merchantId != null) {
                wrapper.eq(CsConversation::getMerchantId, merchantId);
            }
        } else if ("MERCHANT".equals(role)) {
            wrapper.eq(CsConversation::getMerchantId, senderId);
        }
        wrapper.orderByDesc(CsConversation::getUpdateTime).last("LIMIT 1");
        return conversationMapper.selectOne(wrapper);
    }

    private String normalizedRole() {
        String role = AuthContext.getRole();
        if (role == null || role.trim().isEmpty()) {
            return "USER";
        }
        return role.toUpperCase();
    }

    private String stringValue(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private Long longValue(Object value) {
        if (value == null || String.valueOf(value).trim().isEmpty()) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return Long.valueOf(String.valueOf(value));
    }
}
