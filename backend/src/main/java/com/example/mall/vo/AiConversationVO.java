package com.example.mall.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@ApiModel(value = "AI会话VO", description = "AI会话响应对象")
public class AiConversationVO {

    @ApiModelProperty(value = "会话ID")
    private Long id;

    @ApiModelProperty(value = "会话标题")
    private String title;

    @ApiModelProperty(value = "AI模型")
    private String model;

    @ApiModelProperty(value = "消息总数")
    private Integer messageCount;

    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "更新时间")
    private LocalDateTime updateTime;
}
