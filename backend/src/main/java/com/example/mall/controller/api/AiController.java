package com.example.mall.controller.api;

import com.example.mall.common.Result;
import com.example.mall.dto.AiChatDTO;
import com.example.mall.service.AiService;
import com.example.mall.vo.AiConversationVO;
import com.example.mall.vo.AiMessageVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@Api(tags = "前台-AI对话接口")
@RestController
@RequestMapping("/ai")
public class AiController {

    @Autowired
    private AiService aiService;

    private Long getCurrentUserId() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return 1L;
        }
        HttpServletRequest request = attributes.getRequest();
        Long userId = (Long) request.getAttribute("userId");
        return userId != null ? userId : 1L;
    }

    @ApiOperation("普通对话")
    @PostMapping("/chat")
    public Result<AiMessageVO> chat(@Validated @RequestBody AiChatDTO chatDTO) {
        Long userId = getCurrentUserId();
        AiMessageVO messageVO = aiService.chat(chatDTO, userId);
        return Result.success(messageVO);
    }

    @ApiOperation("流式输出（SSE）")
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamChat(
            @ApiParam("会话ID") @RequestParam(required = false) Long conversationId,
            @ApiParam("消息内容") @RequestParam String message,
            @ApiParam("AI模型") @RequestParam(required = false) String model,
            @ApiParam("是否启用RAG") @RequestParam(required = false) Boolean useRag) {
        AiChatDTO chatDTO = new AiChatDTO();
        chatDTO.setConversationId(conversationId);
        chatDTO.setMessage(message);
        chatDTO.setModel(model);
        chatDTO.setUseRag(useRag);
        Long userId = getCurrentUserId();
        return aiService.streamChat(chatDTO, userId);
    }

    @ApiOperation("会话列表")
    @GetMapping("/conversations")
    public Result<List<AiConversationVO>> getConversations() {
        Long userId = getCurrentUserId();
        List<AiConversationVO> list = aiService.getConversationList(userId);
        return Result.success(list);
    }

    @ApiOperation("创建新会话")
    @PostMapping("/conversation")
    public Result<AiConversationVO> createConversation(@RequestBody(required = false) Map<String, String> body) {
        Long userId = getCurrentUserId();
        String model = body != null ? body.get("model") : null;
        String title = body != null ? body.get("title") : null;
        AiConversationVO vo = aiService.createConversation(userId, model);
        if (title != null && !title.isEmpty()) {
            vo.setTitle(title);
        }
        return Result.success(vo);
    }

    @ApiOperation("更新会话标题")
    @PutMapping("/conversation/{id}")
    public Result<Void> updateConversation(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        Long userId = getCurrentUserId();
        String title = body.get("title");
        if (title == null || title.isEmpty()) {
            throw new IllegalArgumentException("标题不能为空");
        }
        aiService.updateConversationTitle(id, userId, title);
        return Result.success();
    }

    @ApiOperation("会话详情（历史消息）")
    @GetMapping("/conversation/{id}")
    public Result<List<AiMessageVO>> getConversationHistory(@ApiParam("会话ID") @PathVariable Long id) {
        Long userId = getCurrentUserId();
        List<AiMessageVO> list = aiService.getConversationHistory(id, userId);
        return Result.success(list);
    }

    @ApiOperation("删除会话")
    @DeleteMapping("/conversation/{id}")
    public Result<Void> deleteConversation(@ApiParam("会话ID") @PathVariable Long id) {
        Long userId = getCurrentUserId();
        aiService.deleteConversation(id, userId);
        return Result.success();
    }
}
