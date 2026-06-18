package com.example.mall.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("orders")
@ApiModel(value = "订单")
public class Orders extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @ApiModelProperty(value = "用户名")
    @TableField(exist = false)
    private String username;

    @ApiModelProperty(value = "订单总金额")
    private BigDecimal totalAmount;

    @ApiModelProperty(value = "应付金额")
    private BigDecimal payAmount;

    @ApiModelProperty(value = "运费金额")
    private BigDecimal freightAmount;

    @ApiModelProperty(value = "优惠金额")
    private BigDecimal discountAmount;

    @ApiModelProperty(value = "支付方式: 1-支付宝, 2-微信, 3-余额")
    private Integer payType;

    @ApiModelProperty(value = "订单状态: 0-待支付, 1-待发货, 2-待收货, 3-已完成, 4-已取消, 5-售后中")
    @TableField("status")
    private Integer orderStatus;

    @ApiModelProperty(value = "收货人姓名")
    @TableField("receiver")
    private String receiverName;

    @ApiModelProperty(value = "收货人电话")
    private String receiverPhone;

    @ApiModelProperty(value = "收货人地址")
    private String receiverAddress;

    @ApiModelProperty(value = "订单备注")
    private String remark;

    @ApiModelProperty(value = "优惠券ID")
    private Long couponId;

    @ApiModelProperty(value = "支付时间")
    private LocalDateTime payTime;

    @ApiModelProperty(value = "发货时间")
    private LocalDateTime deliveryTime;

    @ApiModelProperty(value = "收货时间")
    private LocalDateTime receiveTime;

    @ApiModelProperty(value = "取消时间")
    @TableField(exist = false)
    private LocalDateTime cancelTime;

    @ApiModelProperty(value = "取消原因")
    @TableField(exist = false)
    private String cancelReason;

    @ApiModelProperty(value = "物流公司")
    @TableField("express_company")
    private String logisticsCompany;

    @ApiModelProperty(value = "物流单号")
    @TableField("express_no")
    private String logisticsNo;

    @TableField("tracking_no")
    private String trackingNo;
}
