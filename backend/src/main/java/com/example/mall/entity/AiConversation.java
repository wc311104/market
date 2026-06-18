package com.example.mall.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ai_conversation")
@ApiModel(value = "AI会话", description = "AI会话实体")
public class AiConversation extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @ApiModelProperty(value = "会话标题")
    private String title;

    @ApiModelProperty(value = "AI模型")
    private String model;

    @ApiModelProperty(value = "消息总数")
    private Integer messageCount;

    @ApiModelProperty(value = "状态：0-正常，1-禁用")
    private Integer status;
}
