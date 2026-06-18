package com.example.mall.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@ApiModel(value = "订单列表")
public class OrderListVO {

    @ApiModelProperty(value = "订单ID")
    private Long id;

    @ApiModelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty(value = "订单总金额")
    private BigDecimal totalAmount;

    @ApiModelProperty(value = "应付金额")
    private BigDecimal payAmount;

    @ApiModelProperty(value = "订单状态: 0-待支付, 1-待发货, 2-待收货, 3-已完成, 4-已取消, 5-售后中")
    private Integer orderStatus;

    @ApiModelProperty(value = "订单状态描述")
    private String orderStatusDesc;

    @ApiModelProperty(value = "商品数量")
    private Integer goodsCount;

    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "商品列表（展示前两个）")
    private List<OrderGoodsVO> goodsList;

    @Data
    @ApiModel(value = "订单商品信息")
    public static class OrderGoodsVO {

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
    }
}
