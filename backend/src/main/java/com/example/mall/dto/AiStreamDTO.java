package com.example.mall.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "流式请求", description = "SSE流式请求参数")
public class AiStreamDTO {

    @ApiModelProperty(value = "会话ID")
    private Long conversationId;

    @ApiModelProperty(value = "用户消息内容")
    private String message;

    @ApiModelProperty(value = "AI模型")
    private String model;

    @ApiModelProperty(value = "是否启用RAG知识库")
    private Boolean useRag;
}
