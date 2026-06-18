package com.example.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mall.entity.ProductCategory;
import com.example.mall.mapper.ProductCategoryMapper;
import com.example.mall.service.CategoryService;
import com.example.mall.vo.CategoryVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CategoryServiceImpl extends ServiceImpl<ProductCategoryMapper, ProductCategory> implements CategoryService {

    @Override
    public List<CategoryVO> getCategoryTree() {
        LambdaQueryWrapper<ProductCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductCategory::getStatus, 1);
        wrapper.orderByAsc(ProductCategory::getSort, ProductCategory::getId);

        List<ProductCategory> allCategories = this.list(wrapper);
        if (CollectionUtils.isEmpty(allCategories)) {
            return new ArrayList<>();
        }

        Map<Long, List<CategoryVO>> childrenMap = allCategories.stream()
                .map(category -> {
                    CategoryVO vo = new CategoryVO();
                    BeanUtils.copyProperties(category, vo);
                    vo.setChildren(new ArrayList<>());
                    return vo;
                })
                .collect(Collectors.groupingBy(CategoryVO::getParentId));

        List<CategoryVO> rootCategories = childrenMap.getOrDefault(0L, new ArrayList<>());

        buildCategoryTree(rootCategories, childrenMap);

        return rootCategories;
    }

    @Override
    public List<CategoryVO> getCategoryByParent(Long parentId) {
        LambdaQueryWrapper<ProductCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductCategory::getParentId, parentId);
        wrapper.eq(ProductCategory::getStatus, 1);
        wrapper.orderByAsc(ProductCategory::getSort, ProductCategory::getId);

        List<ProductCategory> categories = this.list(wrapper);
        if (CollectionUtils.isEmpty(categories)) {
            return new ArrayList<>();
        }

        return categories.stream().map(category -> {
            CategoryVO vo = new CategoryVO();
            BeanUtils.copyProperties(category, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    private void buildCategoryTree(List<CategoryVO> categories, Map<Long, List<CategoryVO>> childrenMap) {
        if (CollectionUtils.isEmpty(categories)) {
            return;
        }
        for (CategoryVO category : categories) {
            List<CategoryVO> children = childrenMap.getOrDefault(category.getId(), new ArrayList<>());
            category.setChildren(children);
            buildCategoryTree(children, childrenMap);
        }
    }
}
