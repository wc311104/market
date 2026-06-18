package com.example.mall.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel(value = "购物车VO")
public class CartVO {

    @ApiModelProperty(value = "购物车ID")
    private Long id;

    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @ApiModelProperty(value = "商品ID")
    private Long productId;

    @ApiModelProperty(value = "SKU ID")
    private Long skuId;

    @ApiModelProperty(value = "商品名称")
    private String productName;

    // 前端别名
    @ApiModelProperty(value = "商品名称")
    private String name;

    @ApiModelProperty(value = "商品图片")
    private String productImage;

    // 前端别名
    @ApiModelProperty(value = "商品图片")
    private String image;

    @ApiModelProperty(value = "SKU规格描述")
    private String skuSpecs;

    // 前端别名
    @ApiModelProperty(value = "SKU规格描述")
    private String spec;

    @ApiModelProperty(value = "单价")
    private BigDecimal price;

    @ApiModelProperty(value = "数量")
    private Integer quantity;

    @ApiModelProperty(value = "小计金额")
    private BigDecimal subtotal;

    @ApiModelProperty(value = "是否选中：0-未选中，1-已选中")
    private Integer selected;
}
