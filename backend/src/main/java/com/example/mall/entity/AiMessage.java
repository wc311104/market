package com.example.mall.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ai_message")
@ApiModel(value = "AI消息记录", description = "AI消息记录实体")
public class AiMessage extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "会话ID")
    private Long conversationId;

    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @ApiModelProperty(value = "角色：user-用户，assistant-助手")
    private String role;

    @ApiModelProperty(value = "消息内容")
    private String content;

    @ApiModelProperty(value = "AI模型")
    private String model;

    @ApiModelProperty(value = "RAG检索到的知识")
    private String ragKnowledge;

    @ApiModelProperty(value = "token使用量")
    private Integer tokenUsage;

    @ApiModelProperty(value = "状态：0-正常，1-失败")
    private Integer status;
}
