package com.example.mall.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("product")
public class Goods extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String name;

    private String description;

    private String image;

    private String images;

    private BigDecimal price;

    private BigDecimal originalPrice;

    private Integer stock;

    private Integer sales;

    private Long categoryId;

    private String categoryName;

    private Integer status;

    private Integer sort;

    private Long merchantId;

    private Integer reviewStatus;

    private String reviewRemark;

    private String brand;
}
