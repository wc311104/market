package com.example.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.mall.entity.ProductCategory;
import com.example.mall.vo.CategoryVO;

import java.util.List;

public interface CategoryService extends IService<ProductCategory> {

    List<CategoryVO> getCategoryTree();

    List<CategoryVO> getCategoryByParent(Long parentId);
}
