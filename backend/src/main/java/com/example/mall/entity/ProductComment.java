package com.example.mall.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("product_comment")
@ApiModel(value = "商品评价")
public class ProductComment extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "商品ID")
    private Long productId;

    @ApiModelProperty(value = "订单ID")
    private Long orderId;

    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @ApiModelProperty(value = "用户昵称")
    private String nickname;

    @ApiModelProperty(value = "用户头像")
    private String avatar;

    @ApiModelProperty(value = "评分：1-5星")
    private Integer rating;

    @ApiModelProperty(value = "评价内容")
    private String content;

    @ApiModelProperty(value = "评价图片，逗号分隔")
    private String images;

    @ApiModelProperty(value = "是否匿名：0-否，1-是")
    private Integer isAnonymous;

    @ApiModelProperty(value = "是否置顶：0-否，1-是")
    private Integer isTop;

    @ApiModelProperty(value = "状态：0-待审核，1-已通过，2-已驳回")
    private Integer status;

    @ApiModelProperty(value = "商家回复")
    private String reply;

    @ApiModelProperty(value = "商家回复时间")
    private java.time.LocalDateTime replyTime;
}
