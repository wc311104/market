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
@TableName("product_sku")
@ApiModel(value = "商品SKU")
public class ProductSku extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "商品ID")
    @TableField("product_id")
    private Long productId;

    @ApiModelProperty(value = "SKU规格，JSON格式，如{\"颜色\":\"红色\",\"尺寸\":\"M\"}")
    @TableField("specs")
    private String specs;

    @ApiModelProperty(value = "SKU图片")
    @TableField("image")
    private String image;

    @ApiModelProperty(value = "SKU价格")
    @TableField("price")
    private BigDecimal price;

    @ApiModelProperty(value = "SKU原价")
    @TableField("original_price")
    private BigDecimal originalPrice;

    @ApiModelProperty(value = "SKU库存")
    @TableField("stock")
    private Integer stock;

    @ApiModelProperty(value = "SKU编码")
    @TableField("sku_code")
    private String skuCode;

    @ApiModelProperty(value = "状态：0-禁用，1-启用")
    @TableField("status")
    private Integer status;
}
