package com.example.mall.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("order_item")
@ApiModel(value = "订单项")
public class OrderItem extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "订单ID")
    private Long orderId;

    @ApiModelProperty(value = "订单号")
    @TableField(exist = false)
    private String orderNo;

    @ApiModelProperty(value = "商品ID")
    @TableField("product_id")
    private Long goodsId;

    @ApiModelProperty(value = "商品名称")
    @TableField("product_name")
    private String goodsName;

    @ApiModelProperty(value = "商品图片")
    @TableField("product_image")
    private String goodsImage;

    @ApiModelProperty(value = "商品单价")
    @TableField("price")
    private BigDecimal goodsPrice;

    @ApiModelProperty(value = "购买数量")
    @TableField("quantity")
    private Integer goodsQuantity;

    @ApiModelProperty(value = "商品总金额")
    @TableField("total_price")
    private BigDecimal goodsAmount;

    @ApiModelProperty(value = "规格ID")
    private Long skuId;

    @ApiModelProperty(value = "规格名称")
    @TableField("specs_name")
    private String skuName;
}
