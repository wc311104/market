package com.example.mall.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "商品查询条件")
public class ProductQueryDTO extends PageDTO {

    @ApiModelProperty(value = "搜索关键词")
    private String keyword;

    @ApiModelProperty(value = "一级分类ID")
    private Long categoryId;

    @ApiModelProperty(value = "二级分类ID")
    private Long categoryId2;

    @ApiModelProperty(value = "三级分类ID")
    private Long categoryId3;

    @ApiModelProperty(value = "最低价格")
    private BigDecimal minPrice;

    @ApiModelProperty(value = "最高价格")
    private BigDecimal maxPrice;

    @ApiModelProperty(value = "排序字段")
    private String sort;

    @ApiModelProperty(value = "排序类型：sales-销量，price-价格，new-新品，default-默认")
    private String sortType;

    @ApiModelProperty(value = "排序方向：asc-升序，desc-降序")
    private String sortDirection;

    @ApiModelProperty(value = "是否新品：0-否，1-是")
    private Integer isNew;

    @ApiModelProperty(value = "是否热销：0-否，1-是")
    private Integer isHot;

    @ApiModelProperty(value = "是否推荐：0-否，1-是")
    private Integer isRecommend;
}
