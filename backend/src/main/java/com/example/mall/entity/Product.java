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
@TableName("product")
@ApiModel(value = "商品")
public class Product extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "商品名称")
    @TableField("name")
    private String name;

    @ApiModelProperty(value = "商品副标题")
    @TableField("subtitle")
    private String subtitle;

    @ApiModelProperty(value = "商品主图")
    @TableField("main_image")
    private String mainImage;

    @ApiModelProperty(value = "商品轮播图，逗号分隔")
    @TableField("sub_images")
    private String subImages;

    @ApiModelProperty(value = "商品详情")
    @TableField("detail")
    private String detail;

    @ApiModelProperty(value = "详情描述")
    @TableField("description")
    private String description;

    @ApiModelProperty(value = "商品原价")
    @TableField("original_price")
    private BigDecimal originalPrice;

    @ApiModelProperty(value = "商品现价")
    @TableField("price")
    private BigDecimal price;

    @ApiModelProperty(value = "库存总数")
    @TableField("stock")
    private Integer stock;

    @ApiModelProperty(value = "销量")
    @TableField("sales")
    private Integer sales;

    @ApiModelProperty(value = "一级分类ID")
    @TableField("category_id")
    private Long categoryId;

    @ApiModelProperty(value = "二级分类ID")
    @TableField("category_id2")
    private Long categoryId2;

    @ApiModelProperty(value = "三级分类ID")
    @TableField("category_id3")
    private Long categoryId3;

    @ApiModelProperty(value = "分类名称路径，用/分隔")
    @TableField("category_path")
    private String categoryPath;

    @ApiModelProperty(value = "是否新品：0-否，1-是")
    @TableField("is_new")
    private Integer isNew;

    @ApiModelProperty(value = "是否热销：0-否，1-是")
    @TableField("is_hot")
    private Integer isHot;

    @ApiModelProperty(value = "是否推荐：0-否，1-是")
    @TableField("is_recommend")
    private Integer isRecommend;

    @ApiModelProperty(value = "状态：0-下架，1-上架")
    @TableField("status")
    private Integer status;

    @ApiModelProperty(value = "排序")
    @TableField("sort")
    private Integer sort;

    @TableField("merchant_id")
    private Long merchantId;

    @TableField("review_status")
    private Integer reviewStatus;

    @TableField("review_remark")
    private String reviewRemark;

    @TableField("brand")
    private String brand;
}
