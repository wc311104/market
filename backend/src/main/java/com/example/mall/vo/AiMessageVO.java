package com.example.mall.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@ApiModel(value = "AI消息VO", description = "AI消息响应对象")
public class AiMessageVO {

    @ApiModelProperty(value = "消息ID")
    private Long id;

    @ApiModelProperty(value = "会话ID")
    private Long conversationId;

    @ApiModelProperty(value = "角色：user-用户，assistant-助手")
    private String role;

    @ApiModelProperty(value = "消息内容")
    private String content;

    @ApiModelProperty(value = "AI模型")
    private String model;

    @ApiModelProperty(value = "RAG检索到的知识")
    private String ragKnowledge;

    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;
}
