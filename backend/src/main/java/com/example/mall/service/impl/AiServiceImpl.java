package com.example.mall.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mall.common.BizException;
import com.example.mall.dto.AiChatDTO;
import com.example.mall.entity.AiConversation;
import com.example.mall.entity.AiMessage;
import com.example.mall.entity.Product;
import com.example.mall.mapper.AiConversationMapper;
import com.example.mall.mapper.AiMessageMapper;
import com.example.mall.mapper.ProductMapper;
import com.example.mall.service.AiService;
import com.example.mall.vo.AiConversationVO;
import com.example.mall.vo.AiMessageVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AiServiceImpl extends ServiceImpl<AiConversationMapper, AiConversation> implements AiService {

    @Autowired
    private AiMessageMapper aiMessageMapper;

    @Autowired
    private ProductMapper productMapper;

    @Value("${deepseek.api-key:}")
    private String deepseekApiKey;

    @Value("${deepseek.base-url:https://api.deepseek.com}")
    private String deepseekBaseUrl;

    @Value("${deepseek.model:deepseek-chat}")
    private String deepseekModel;

    @Value("${deepseek.max-tokens:2048}")
    private int deepseekMaxTokens;

    @Value("${deepseek.temperature:0.7}")
    private double deepseekTemperature;

    private final RestTemplate restTemplate = new RestTemplateBuilder().build();

    private static final Set<String> SUPPORTED_MODELS = new HashSet<>(Arrays.asList(
            "gpt-3.5", "gpt-4", "qwen-turbo", "deepseek-chat"));
    private static final String DEFAULT_MODEL = "deepseek-chat";

    /** AI系统提示词 - 让AI扮演商城购物助手 */
    private static final String SYSTEM_PROMPT = "你是一个友好的AI智能助手，主要服务于AI智能商城。你的职责包括：\n" +
            "1. 根据用户需求推荐合适的商品\n" +
            "2. 解答商品参数、价格、规格等问题\n" +
            "3. 提供售后、退换货、配送等购物咨询\n" +
            "4. 回答用户的其他问题（如闲聊、知识问答、计算等），保持友好热情\n" +
            "\n" +
            "重要规则：\n" +
            "- 当用户要求推荐商品时，你必须在回复中包含商品推荐列表，格式如下：\n" +
            "  [PRODUCT_LIST_START]\n" +
            "  {\"id\":商品ID,\"name\":\"商品名\",\"price\":价格,\"originalPrice\":原价,\"mainImage\":\"图片路径\",\"subtitle\":\"副标题\",\"sales\":销量}\n" +
            "  [PRODUCT_LIST_END]\n" +
            "- 每次推荐4个最相关的热门商品\n" +
            "- 商品信息必须真实准确，价格以元为单位\n" +
            "- 用中文回复";

    private final ExecutorService executorService = Executors.newCachedThreadPool();

    // ==================== 会话管理 ====================

    @Override
    public AiConversationVO createConversation(Long userId, String model) {
        if (model == null || !SUPPORTED_MODELS.contains(model)) {
            model = DEFAULT_MODEL;
        }
        AiConversation conversation = new AiConversation();
        conversation.setUserId(userId);
        conversation.setTitle("新对话");
        conversation.setModel(model);
        conversation.setMessageCount(0);
        conversation.setStatus(0);
        save(conversation);

        AiConversationVO vo = new AiConversationVO();
        BeanUtils.copyProperties(conversation, vo);
        return vo;
    }

    @Override
    public List<AiConversationVO> getConversationList(Long userId) {
        LambdaQueryWrapper<AiConversation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiConversation::getUserId, userId)
                .eq(AiConversation::getStatus, 0)
                .orderByDesc(AiConversation::getUpdateTime);
        List<AiConversation> list = list(wrapper);
        return list.stream().map(item -> {
            AiConversationVO vo = new AiConversationVO();
            BeanUtils.copyProperties(item, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public void deleteConversation(Long conversationId, Long userId) {
        AiConversation conversation = getById(conversationId);
        if (conversation == null || !conversation.getUserId().equals(userId)) {
            throw new BizException("会话不存在或无权限");
        }
        removeById(conversationId);
        LambdaQueryWrapper<AiMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiMessage::getConversationId, conversationId);
        aiMessageMapper.delete(wrapper);
    }

    @Override
    public void updateConversationTitle(Long conversationId, Long userId, String title) {
        AiConversation conversation = getById(conversationId);
        if (conversation == null || !conversation.getUserId().equals(userId)) {
            throw new BizException("会话不存在或无权限");
        }
        conversation.setTitle(title);
        updateById(conversation);
    }

    @Override
    public List<AiMessageVO> getConversationHistory(Long conversationId, Long userId) {
        AiConversation conversation = getById(conversationId);
        if (conversation == null || !conversation.getUserId().equals(userId)) {
            throw new BizException("会话不存在或无权限");
        }
        LambdaQueryWrapper<AiMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiMessage::getConversationId, conversationId)
                .eq(AiMessage::getStatus, 0)
                .orderByAsc(AiMessage::getCreateTime);
        List<AiMessage> list = aiMessageMapper.selectList(wrapper);
        return list.stream().map(item -> {
            AiMessageVO vo = new AiMessageVO();
            BeanUtils.copyProperties(item, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public String switchModel(String model) {
        if (model == null || model.trim().isEmpty()) {
            return DEFAULT_MODEL;
        }
        model = model.trim().toLowerCase();
        if (!SUPPORTED_MODELS.contains(model)) {
            log.warn("不支持的模型：{}，使用默认模型：{}", model, DEFAULT_MODEL);
            return DEFAULT_MODEL;
        }
        return model;
    }

    // ==================== 非流式对话 ====================

    @Override
    public AiMessageVO chat(AiChatDTO chatDTO, Long userId) {
        String model = switchModel(chatDTO.getModel());
        Long conversationId = chatDTO.getConversationId();

        if (conversationId == null) {
            AiConversationVO conversationVO = createConversation(userId, model);
            conversationId = conversationVO.getId();
        }

        AiConversation conversation = getById(conversationId);
        if (conversation == null || !conversation.getUserId().equals(userId)) {
            throw new BizException("会话不存在或无权限");
        }

        // 保存用户消息
        saveUserMessage(conversationId, userId, chatDTO.getMessage(), model);

        // 调用AI获取回复
        String responseContent = callDeepseekApi(chatDTO.getMessage(), conversationId, false);

        // 保存AI回复
        AiMessage assistantMessage = saveAssistantMessage(
                conversationId, userId, responseContent, model, null);

        // 更新会话
        updateConversationAfterReply(conversation, chatDTO.getMessage());

        AiMessageVO vo = new AiMessageVO();
        BeanUtils.copyProperties(assistantMessage, vo);
        return vo;
    }

    // ==================== 流式对话（SSE）====================

    @Override
    public SseEmitter streamChat(AiChatDTO chatDTO, Long userId) {
        SseEmitter emitter = new SseEmitter(60000L); // 60秒超时
        String model = switchModel(chatDTO.getModel());
        Long conversationId = chatDTO.getConversationId();

        if (conversationId == null) {
            AiConversationVO conversationVO = createConversation(userId, model);
            conversationId = conversationVO.getId();
        }

        final Long finalConversationId = conversationId;
        AiConversation conversation = getById(conversationId);
        if (conversation == null || !conversation.getUserId().equals(userId)) {
            sendSseError(emitter, "会话不存在或无权限");
            return emitter;
        }

        // 保存用户消息
        saveUserMessage(conversationId, userId, chatDTO.getMessage(), model);

        // 异步调用DeepSeek流式API
        final AiConversation convRef = conversation;
        executorService.execute(() -> {
            try {
                StringBuilder fullResponse = new StringBuilder();
                String streamedContent = callDeepseekStreamApi(
                        chatDTO.getMessage(), finalConversationId,
                        chunk -> {
                            try {
                                fullResponse.append(chunk);
                                emitter.send(SseEmitter.event().name("message").data(chunk));
                            } catch (IOException e) {
                                log.error("SSE发送chunk失败", e);
                            }
                        });

                if (streamedContent != null && !streamedContent.isEmpty()) {
                    // 保存AI回复
                    AiMessage assistantMessage = saveAssistantMessage(
                            finalConversationId, userId, streamedContent, model, null);

                    // 更新会话
                    updateConversationAfterReply(convRef, chatDTO.getMessage());
                } else {
                    // API失败，使用兜底Mock
                    log.warn("DeepSeek API返回空，使用Mock回复");
                    String mockResponse = generateFallbackResponse(chatDTO.getMessage());
                    fullResponse.setLength(0);
                    fullResponse.append(mockResponse);
                    // 发送mock内容的剩余部分（如果有的话）
                    for (int i = 0; i < mockResponse.length(); i += 3) {
                        int end = Math.min(i + 3, mockResponse.length());
                        emitter.send(SseEmitter.event().name("message")
                                .data(mockResponse.substring(i, end)));
                        Thread.sleep(30);
                    }
                    saveAssistantMessage(finalConversationId, userId, mockResponse, model, null);
                    updateConversationAfterReply(convRef, chatDTO.getMessage());
                }

                emitter.send(SseEmitter.event().name("complete").data("[DONE]"));
                emitter.complete();
            } catch (Exception e) {
                log.error("SSE流式输出异常", e);
                try {
                    emitter.completeWithError(e);
                } catch (Exception ignored) {}
            }
        });

        emitter.onCompletion(() -> log.info("SSE连接关闭，用户：{}，会话：{}", userId, finalConversationId));
        emitter.onTimeout(() -> log.warn("SSE连接超时，用户：{}，会话：{}", userId, finalConversationId));

        return emitter;
    }

    // ==================== DeepSeek API 调用 ====================

    /**
     * 调用DeepSeek非流式API
     */
    private String callDeepseekApi(String userMessage, Long conversationId, boolean includeHistory) {
        if (deepseekApiKey == null || deepseekApiKey.isEmpty() || deepseekApiKey.contains("your-deepseek")) {
            log.warn("DeepSeek API Key未配置，使用Mock回复");
            return generateFallbackResponse(userMessage);
        }

        try {
            // 构建消息列表
            List<Map<String, String>> messages = buildMessages(userMessage, conversationId, includeHistory);

            // 构建请求体
            JSONObject requestBody = new JSONObject();
            requestBody.put("model", deepseekModel);
            requestBody.put("messages", messages);
            requestBody.put("max_tokens", deepseekMaxTokens);
            requestBody.put("temperature", deepseekTemperature);
            requestBody.put("stream", false);

            // 发送请求
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(deepseekApiKey);

            HttpEntity<String> entity = new HttpEntity<>(requestBody.toJSONString(), headers);
            String url = deepseekBaseUrl + "/chat/completions";

            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JSONObject result = JSON.parseObject(response.getBody());
                JSONArray choices = result.getJSONArray("choices");
                if (choices != null && !choices.isEmpty()) {
                    JSONObject choice = choices.getJSONObject(0);
                    JSONObject message = choice.getJSONObject("message");
                    if (message != null) {
                        String content = message.getString("content");
                        log.info("DeepSeek API响应成功，长度：{}", content.length());
                        return content;
                    }
                }
            }
            log.error("DeepSeek API响应异常：{}", response.getBody());
        } catch (Exception e) {
            log.error("调用DeepSeek API失败", e);
        }

        return generateFallbackResponse(userMessage);
    }

    /**
     * 调用DeepSeek流式API
     */
    private String callDeepseekStreamApi(String userMessage, Long conversationId,
                                         StreamCallback callback) throws Exception {
        if (deepseekApiKey == null || deepseekApiKey.isEmpty() || deepseekApiKey.contains("your-deepseek")) {
            log.warn("DeepSeek API Key未配置，无法使用流式API");
            return null;
        }

        URL url = new URL(deepseekBaseUrl + "/chat/completions");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Authorization", "Bearer " + deepseekApiKey);
        conn.setDoOutput(true);
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(60000);

        // 构建请求体
        List<Map<String, String>> messages = buildMessages(userMessage, conversationId, true);
        JSONObject requestBody = new JSONObject();
        requestBody.put("model", deepseekModel);
        requestBody.put("messages", messages);
        requestBody.put("max_tokens", deepseekMaxTokens);
        requestBody.put("temperature", deepseekTemperature);
        requestBody.put("stream", true);

        // 发送请求
        conn.getOutputStream().write(requestBody.toJSONString().getBytes(StandardCharsets.UTF_8));
        conn.getOutputStream().flush();

        // 读取流式响应
        StringBuilder fullContent = new StringBuilder();
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));

        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (!line.startsWith("data: ")) continue;

            String data = line.substring(6).trim();
            if ("[DONE]".equals(data)) break;

            try {
                JSONObject chunk = JSON.parseObject(data);
                JSONArray choices = chunk.getJSONArray("choices");
                if (choices != null && !choices.isEmpty()) {
                    JSONObject delta = choices.getJSONObject(0).getJSONObject("delta");
                    if (delta != null && delta.containsKey("content")) {
                        String content = delta.getString("content");
                        if (content != null && !content.isEmpty()) {
                            fullContent.append(content);
                            callback.onChunk(content);
                        }
                    }
                }
            } catch (Exception e) {
                // 忽略解析错误继续读取
            }
        }
        reader.close();
        conn.disconnect();

        log.info("DeepSeek流式API完成，总长度：{}", fullContent.length());
        return fullContent.toString();
    }

    /**
     * 构建发送给AI的消息列表（含系统提示和上下文）
     */
    private List<Map<String, String>> buildMessages(String userMessage, Long conversationId, boolean includeHistory) {
        List<Map<String, String>> messages = new ArrayList<>();

        // 系统提示词
        Map<String, String> systemMsg = new HashMap<>();
        systemMsg.put("role", "system");

        // 如果是推荐类问题，注入当前热销商品信息作为上下文
        String enhancedSystemPrompt = SYSTEM_PROMPT;
        if (isRecommendationRequest(userMessage)) {
            String productContext = buildProductContext();
            enhancedSystemPrompt += "\n\n【当前商城热门商品数据】（推荐时请从此列表中选择）：\n" + productContext;
        }
        systemMsg.put("content", enhancedSystemPrompt);
        messages.add(systemMsg);

        // 历史消息（保持最近10轮上下文）
        if (includeHistory && conversationId != null) {
            LambdaQueryWrapper<AiMessage> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(AiMessage::getConversationId, conversationId)
                    .eq(AiMessage::getStatus, 0)
                    .orderByAsc(AiMessage::getCreateTime)
                    .last("LIMIT 20"); // 最近10轮=20条消息
            List<AiMessage> history = aiMessageMapper.selectList(wrapper);
            for (AiMessage msg : history) {
                Map<String, String> m = new HashMap<>();
                m.put("role", msg.getRole());
                m.put("content", msg.getContent());
                messages.add(m);
            }
        }

        // 当前用户消息
        Map<String, String> userMsg = new HashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content", userMessage);
        messages.add(userMsg);

        return messages;
    }

    /**
     * 判断是否为商品推荐请求
     */
    private boolean isRecommendationRequest(String message) {
        String lower = message.toLowerCase();
        return lower.contains("推荐") || lower.contains("介绍") ||
               lower.contains("有什么") || lower.contains("买什么") ||
               lower.contains("哪个好") || lower.contains("适合") ||
               lower.contains("手机") || lower.contains("电脑") ||
               lower.contains("耳机") || lower.contains("手表") ||
               lower.contains("空调") || lower.contains("冰箱");
    }

    /**
     * 构建商品上下文信息供AI参考
     */
    private String buildProductContext() {
        List<Product> products = getRecommendProducts(10);
        StringBuilder sb = new StringBuilder();
        for (Product p : products) {
            sb.append(String.format("- ID:%d | %s | ¥%.0f | 销量%d | %s\n",
                    p.getId(), p.getName(), p.getPrice(),
                    p.getSales() != null ? p.getSales() : 0,
                    p.getSubtitle() != null ? p.getSubtitle() : ""));
        }
        return sb.toString();
    }

    // ==================== 兜底Mock回复 ====================

    /**
     * 当AI API不可用时的兜底回复
     */
    private String generateFallbackResponse(String message) {
        StringBuilder response = new StringBuilder();

        if (message.contains("你好") || message.contains("您好") || message.toLowerCase().contains("hi")) {
            response.append("您好！我是您的AI购物助手，有什么可以帮助您的吗？\n");
            response.append("我可以帮您：\n");
            response.append("1. 推荐商品\n");
            response.append("2. 解答商品参数问题\n");
            response.append("3. 说明售后规则\n");
            response.append("4. 解答购物疑问\n");
        } else if (isRecommendationRequest(message)) {
            response.append("为您推荐以下热门商品：\n\n");
            List<Product> products = getRecommendProducts();
            StringBuilder productListJson = new StringBuilder();
            productListJson.append("[PRODUCT_LIST_START]\n");
            for (Product p : products) {
                String img = p.getMainImage() != null && !p.getMainImage().isEmpty()
                        ? p.getMainImage() : "/upload/0514e529-6b3e-40d5-9183-84088ddb55e1.jpg";
                String sub = p.getSubtitle() != null ? p.getSubtitle() : "精选好物";
                BigDecimal origPrice = p.getOriginalPrice() != null ? p.getOriginalPrice() : BigDecimal.ZERO;
                int sales = p.getSales() != null ? p.getSales() : 0;
                productListJson.append(String.format(
                        "{\"id\":%d,\"name\":\"%s\",\"price\":%.2f,\"originalPrice\":%.2f,\"mainImage\":\"%s\",\"subtitle\":\"%s\",\"sales\":%d}\n",
                        p.getId(), escapeJson(p.getName()), p.getPrice(), origPrice,
                        escapeJson(img), escapeJson(sub), sales));
            }
            productListJson.append("[PRODUCT_LIST_END]");
            response.append(productListJson.toString());
            response.append("\n\n点击商品卡片即可查看详情，如需了解更多请告诉我！");
        } else if (message.contains("价格") || message.contains("多少钱")) {
            response.append("我们的商品价格非常有竞争力：\n");
            List<Product> priceProducts = getRecommendProducts(3);
            for (Product p : priceProducts) {
                response.append("- ").append(p.getName()).append("：¥").append(p.getPrice()).append("\n");
            }
            response.append("具体价格请查看商品详情页，经常有优惠活动哦！\n");
        } else if (message.contains("参数") || message.contains("配置")) {
            response.append("商品主要参数包括：\n");
            response.append("- 电子产品：处理器、内存、存储、屏幕、电池\n");
            response.append("- 家电产品：功率、能效、尺寸、重量\n");
            response.append("您想了解哪款商品的具体参数？我可以为您详细介绍。\n");
        } else if (message.contains("售后") || message.contains("退货") || message.contains("保修")) {
            response.append("我们的售后保障非常完善：\n");
            response.append("1. 7天无理由退换货\n");
            response.append("2. 15天质量问题包换\n");
            response.append("3. 1年全国联保\n");
            response.append("4. 专业客服团队随时为您服务\n");
        } else {
            response.append("感谢您的咨询！关于\"").append(message).append("\"，我理解您想了解的内容。\n\n");
            response.append("如果您有具体的商品问题、售后咨询或购物疑问，请告诉我更多细节，我会为您提供更准确的解答。\n\n");
            response.append("您也可以告诉我您的购物需求，我可以为您推荐合适的商品。\n");
        }

        return response.toString();
    }

    // ==================== RAG知识检索（保留）====================

    @Override
    public String ragRetrieve(String query) {
        if (query == null || query.trim().isEmpty()) return null;
        String lowerQuery = query.toLowerCase();
        List<String> relatedKnowledge = new ArrayList<>();

        if (query.contains("参数") || query.contains("配置") || query.contains("规格")) {
            relatedKnowledge.add("商品参数说明：\n1. 手机类：处理器、运存、存储、屏幕尺寸、电池容量\n2. 电脑类：CPU型号、显卡、内存、硬盘、屏幕分辨率\n3. 家电类：功率、能效等级、尺寸、重量");
        }
        if (query.contains("售后") || query.contains("退货") || query.contains("换货") || query.contains("保修")) {
            relatedKnowledge.add("售后规则：7天无理由退换货、15天质量问题包换、1年全国联保");
        }
        if (query.contains("配送") || query.contains("发货") || query.contains("支付") || query.contains("运费")) {
            relatedKnowledge.add("购物须知：下单后24小时发货、支持支付宝/微信/银行卡、满99包邮、3-5工作日送达");
        }

        return relatedKnowledge.isEmpty() ? null : String.join("\n\n", relatedKnowledge);
    }

    @Override
    public String callRealAiApi(String message, String model, String systemPrompt, Double temperature) {
        return callDeepseekApi(message, null, false);
    }

    // ==================== 工具方法 ====================

    private void saveUserMessage(Long conversationId, Long userId, String message, String model) {
        AiMessage userMessage = new AiMessage();
        userMessage.setConversationId(conversationId);
        userMessage.setUserId(userId);
        userMessage.setRole("user");
        userMessage.setContent(message);
        userMessage.setModel(model);
        userMessage.setStatus(0);
        aiMessageMapper.insert(userMessage);
    }

    private AiMessage saveAssistantMessage(Long conversationId, Long userId, String content,
                                            String model, String ragKnowledge) {
        AiMessage assistantMessage = new AiMessage();
        assistantMessage.setConversationId(conversationId);
        assistantMessage.setUserId(userId);
        assistantMessage.setRole("assistant");
        assistantMessage.setContent(content);
        assistantMessage.setModel(model);
        assistantMessage.setRagKnowledge(ragKnowledge);
        assistantMessage.setTokenUsage(content.length());
        assistantMessage.setStatus(0);
        aiMessageMapper.insert(assistantMessage);
        return assistantMessage;
    }

    private void updateConversationAfterReply(AiConversation conversation, String firstMessage) {
        conversation.setMessageCount(conversation.getMessageCount() + 2);
        if ("新对话".equals(conversation.getTitle())) {
            conversation.setTitle(firstMessage.length() > 20
                    ? firstMessage.substring(0, 20) + "..." : firstMessage);
        }
        updateById(conversation);
    }

    private void sendSseError(SseEmitter emitter, String errorMsg) {
        try {
            emitter.send(SseEmitter.event().name("error").data(errorMsg));
        } catch (IOException e) {
            log.error("SSE发送错误", e);
        }
        emitter.complete();
    }

    private List<Product> getRecommendProducts() {
        return getRecommendProducts(4);
    }

    private List<Product> getRecommendProducts(int limit) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1)
               .eq(Product::getIsHot, 1)
               .orderByDesc(Product::getSales)
               .last("LIMIT " + limit);
        List<Product> hotProducts = productMapper.selectList(wrapper);

        if (hotProducts.size() < limit) {
            LambdaQueryWrapper<Product> newWrapper = new LambdaQueryWrapper<>();
            newWrapper.eq(Product::getStatus, 1)
                      .eq(Product::getIsNew, 1)
                      .orderByDesc(Product::getCreateTime)
                      .last("LIMIT " + (limit - hotProducts.size()));
            List<Product> newProducts = productMapper.selectList(newWrapper);
            Set<Long> existingIds = hotProducts.stream().map(Product::getId).collect(Collectors.toSet());
            for (Product p : newProducts) {
                if (!existingIds.contains(p.getId())) {
                    hotProducts.add(p);
                    existingIds.add(p.getId());
                }
            }
        }

        if (hotProducts.size() < limit) {
            LambdaQueryWrapper<Product> allWrapper = new LambdaQueryWrapper<>();
            allWrapper.eq(Product::getStatus, 1)
                      .orderByDesc(Product::getCreateTime)
                      .last("LIMIT " + (limit - hotProducts.size()));
            List<Product> others = productMapper.selectList(allWrapper);
            Set<Long> existingIds = hotProducts.stream().map(Product::getId).collect(Collectors.toSet());
            for (Product p : others) {
                if (!existingIds.contains(p.getId())) {
                    hotProducts.add(p);
                }
            }
        }

        return hotProducts;
    }

    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }

    /** 流式回调接口 */
    @FunctionalInterface
    private interface StreamCallback {
        void onChunk(String chunk) throws IOException;
    }
}
