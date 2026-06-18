package com.example.mall.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel(value = "商品列表VO")
public class ProductListVO {

    @ApiModelProperty(value = "商品ID")
    private Long id;

    @ApiModelProperty(value = "商品名称")
    private String name;

    @ApiModelProperty(value = "商品副标题")
    private String subtitle;

    @ApiModelProperty(value = "商品主图")
    private String mainImage;

    @ApiModelProperty(value = "商品原价")
    private BigDecimal originalPrice;

    @ApiModelProperty(value = "商品现价")
    private BigDecimal price;

    @ApiModelProperty(value = "库存总数")
    private Integer stock;

    @ApiModelProperty(value = "销量")
    private Integer sales;

    @ApiModelProperty(value = "分类ID")
    private Long categoryId;

    @ApiModelProperty(value = "分类名称路径")
    private String categoryPath;

    @ApiModelProperty(value = "是否新品：0-否，1-是")
    private Integer isNew;

    @ApiModelProperty(value = "是否热销：0-否，1-是")
    private Integer isHot;

    @ApiModelProperty(value = "是否推荐：0-否，1-是")
    private Integer isRecommend;
}
