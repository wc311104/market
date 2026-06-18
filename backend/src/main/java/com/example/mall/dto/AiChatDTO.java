package com.example.mall.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
@ApiModel(value = "AI聊天请求", description = "AI聊天请求参数")
public class AiChatDTO {

    @ApiModelProperty(value = "会话ID，新建会话传null")
    private Long conversationId;

    @NotBlank(message = "消息内容不能为空")
    @ApiModelProperty(value = "用户消息内容", required = true)
    private String message;

    @ApiModelProperty(value = "AI模型：gpt-3.5, gpt-4, qwen-turbo")
    private String model;

    @ApiModelProperty(value = "是否启用RAG知识库")
    private Boolean useRag;

    @ApiModelProperty(value = "系统提示词")
    private String systemPrompt;

    @ApiModelProperty(value = "温度：0-1")
    private Double temperature;
}
