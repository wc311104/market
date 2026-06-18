package com.example.mall.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@ApiModel(value = "订单详情")
public class OrderVO {

    @ApiModelProperty(value = "订单ID")
    private Long id;

    @ApiModelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @ApiModelProperty(value = "用户名")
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

    @ApiModelProperty(value = "支付方式描述")
    private String payTypeDesc;

    @ApiModelProperty(value = "订单状态: 0-待支付, 1-待发货, 2-待收货, 3-已完成, 4-已取消, 5-售后中")
    private Integer orderStatus;

    @ApiModelProperty(value = "订单状态描述")
    private String orderStatusDesc;

    @ApiModelProperty(value = "收货人姓名")
    private String receiverName;

    @ApiModelProperty(value = "收货人电话")
    private String receiverPhone;

    @ApiModelProperty(value = "收货人地址")
    private String receiverAddress;

    @ApiModelProperty(value = "订单备注")
    private String remark;

    @ApiModelProperty(value = "支付时间")
    private LocalDateTime payTime;

    @ApiModelProperty(value = "发货时间")
    private LocalDateTime deliveryTime;

    @ApiModelProperty(value = "收货时间")
    private LocalDateTime receiveTime;

    @ApiModelProperty(value = "取消时间")
    private LocalDateTime cancelTime;

    @ApiModelProperty(value = "取消原因")
    private String cancelReason;

    @ApiModelProperty(value = "物流公司")
    private String logisticsCompany;

    @ApiModelProperty(value = "物流单号")
    private String logisticsNo;

    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "订单项列表")
    private List<OrderItemVO> orderItems;

    @Data
    @ApiModel(value = "订单项详情")
    public static class OrderItemVO {

        @ApiModelProperty(value = "订单项ID")
        private Long id;

        @ApiModelProperty(value = "商品ID")
        private Long goodsId;

        @ApiModelProperty(value = "商品名称")
        private String goodsName;

        @ApiModelProperty(value = "商品图片")
        private String goodsImage;

        @ApiModelProperty(value = "商品单价")
        private BigDecimal goodsPrice;

        @ApiModelProperty(value = "购买数量")
        private Integer goodsQuantity;

        @ApiModelProperty(value = "商品总金额")
        private BigDecimal goodsAmount;

        @ApiModelProperty(value = "规格ID")
        private Long skuId;

        @ApiModelProperty(value = "规格名称")
        private String skuName;
    }
}
