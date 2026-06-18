package com.example.mall.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel(value = "SKU操作DTO")
public class ProductSkuDTO {

    @ApiModelProperty(value = "SKU ID")
    private Long id;

    @ApiModelProperty(value = "商品ID")
    private Long productId;

    @ApiModelProperty(value = "SKU规格，JSON格式")
    private String specs;

    @ApiModelProperty(value = "SKU图片")
    private String image;

    @ApiModelProperty(value = "SKU价格")
    private BigDecimal price;

    @ApiModelProperty(value = "SKU原价")
    private BigDecimal originalPrice;

    @ApiModelProperty(value = "SKU库存")
    private Integer stock;

    @ApiModelProperty(value = "SKU编码")
    private String skuCode;

    @ApiModelProperty(value = "状态：0-禁用，1-启用")
    private Integer status;
}
