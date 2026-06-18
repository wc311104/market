package com.example.mall.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("coupon")
@ApiModel(value = "优惠券")
public class Coupon extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "优惠券名称")
    private String name;

    @ApiModelProperty(value = "优惠券类型: 1-满减券, 2-折扣券, 3-无门槛券")
    private Integer type;

    @ApiModelProperty(value = "优惠金额")
    private BigDecimal discountAmount;

    @ApiModelProperty(value = "折扣率(0-1)")
    private BigDecimal discountRate;

    @ApiModelProperty(value = "使用门槛金额")
    private BigDecimal minAmount;

    @ApiModelProperty(value = "发行数量")
    private Integer totalCount;

    @ApiModelProperty(value = "已领取数量")
    private Integer receivedCount;

    @ApiModelProperty(value = "已使用数量")
    private Integer usedCount;

    @ApiModelProperty(value = "每人限领数量")
    private Integer limitPerUser;

    @ApiModelProperty(value = "有效期开始时间")
    private LocalDateTime startTime;

    @ApiModelProperty(value = "有效期结束时间")
    private LocalDateTime endTime;

    @ApiModelProperty(value = "使用范围: 1-全场通用, 2-指定分类, 3-指定商品")
    private Integer useScope;

    @ApiModelProperty(value = "适用分类ID，多个逗号分隔")
    private String categoryIds;

    @ApiModelProperty(value = "适用商品ID，多个逗号分隔")
    private String goodsIds;

    @ApiModelProperty(value = "优惠券状态: 0-未开始, 1-进行中, 2-已结束")
    private Integer status;

    @ApiModelProperty(value = "优惠券描述")
    private String description;
}
