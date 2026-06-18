package com.example.mall.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("product_category")
@ApiModel(value = "商品分类", description = "商品分类实体")
public class Category extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "父级分类ID")
    private Long parentId;

    @ApiModelProperty(value = "分类名称")
    private String name;

    @ApiModelProperty(value = "分类图标")
    private String icon;

    @ApiModelProperty(value = "排序")
    private Integer sort;

    @ApiModelProperty(value = "状态：0-正常，1-禁用")
    private Integer status;

    @ApiModelProperty(value = "层级: 1-一级分类, 2-二级分类, 3-三级分类")
    @TableField(exist = false)
    private Integer level;

    @ApiModelProperty(value = "子分类列表")
    @TableField(exist = false)
    private List<Category> children;
}
