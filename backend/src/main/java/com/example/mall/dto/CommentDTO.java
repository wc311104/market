package com.example.mall.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@ApiModel(value = "评价DTO")
public class CommentDTO {

    @ApiModelProperty(value = "商品ID", required = true)
    @NotNull(message = "商品ID不能为空")
    private Long productId;

    @ApiModelProperty(value = "订单ID")
    private Long orderId;

    @ApiModelProperty(value = "评分：1-5星", required = true, example = "5")
    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最小为1")
    @Max(value = 5, message = "评分最大为5")
    private Integer rating;

    @ApiModelProperty(value = "评价内容", required = true)
    @NotBlank(message = "评价内容不能为空")
    private String content;

    @ApiModelProperty(value = "评价图片，逗号分隔")
    private String images;

    @ApiModelProperty(value = "是否匿名：0-否，1-是", example = "0")
    private Integer isAnonymous = 0;
}
