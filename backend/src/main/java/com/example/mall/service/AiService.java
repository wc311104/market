package com.example.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.mall.dto.AiChatDTO;
import com.example.mall.entity.AiConversation;
import com.example.mall.entity.AiMessage;
import com.example.mall.vo.AiConversationVO;
import com.example.mall.vo.AiMessageVO;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

public interface AiService extends IService<AiConversation> {

    AiConversationVO createConversation(Long userId, String model);

    AiMessageVO chat(AiChatDTO chatDTO, Long userId);

    SseEmitter streamChat(AiChatDTO chatDTO, Long userId);

    List<AiConversationVO> getConversationList(Long userId);

    List<AiMessageVO> getConversationHistory(Long conversationId, Long userId);

    void deleteConversation(Long conversationId, Long userId);

    void updateConversationTitle(Long conversationId, Long userId, String title);

    String switchModel(String model);

    String ragRetrieve(String query);

    String callRealAiApi(String message, String model, String systemPrompt, Double temperature);
}
