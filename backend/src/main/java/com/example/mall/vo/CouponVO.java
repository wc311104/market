package com.example.mall.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@ApiModel(value = "优惠券VO")
public class CouponVO {

    @ApiModelProperty(value = "优惠券ID")
    private Long id;

    @ApiModelProperty(value = "优惠券名称")
    private String name;

    @ApiModelProperty(value = "优惠券类型: 1-满减券, 2-折扣券, 3-无门槛券")
    private Integer type;

    @ApiModelProperty(value = "优惠券类型描述")
    private String typeDesc;

    @ApiModelProperty(value = "优惠金额")
    private BigDecimal discountAmount;

    @ApiModelProperty(value = "折扣率(0-1)")
    private BigDecimal discountRate;

    @ApiModelProperty(value = "使用门槛金额")
    private BigDecimal minAmount;

    @ApiModelProperty(value = "已领取数量")
    private Integer receivedCount;

    @ApiModelProperty(value = "剩余数量")
    private Integer remainCount;

    @ApiModelProperty(value = "有效期开始时间")
    private LocalDateTime startTime;

    @ApiModelProperty(value = "有效期结束时间")
    private LocalDateTime endTime;

    @ApiModelProperty(value = "使用范围: 1-全场通用, 2-指定分类, 3-指定商品")
    private Integer useScope;

    @ApiModelProperty(value = "使用范围描述")
    private String useScopeDesc;

    @ApiModelProperty(value = "优惠券状态: 0-未开始, 1-进行中, 2-已结束")
    private Integer status;

    @ApiModelProperty(value = "优惠券状态描述")
    private String statusDesc;

    @ApiModelProperty(value = "优惠券描述")
    private String description;

    @ApiModelProperty(value = "用户优惠券ID（我的优惠券时返回）")
    private Long userCouponId;

    @ApiModelProperty(value = "用户优惠券状态: 0-未使用, 1-已使用, 2-已过期（我的优惠券时返回）")
    private Integer userCouponStatus;

    @ApiModelProperty(value = "用户优惠券状态描述（我的优惠券时返回）")
    private String userCouponStatusDesc;
}
