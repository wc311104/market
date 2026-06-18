package com.example.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mall.dto.PageDTO;
import com.example.mall.entity.Category;
import com.example.mall.entity.Goods;
import com.example.mall.entity.GoodsSku;
import com.example.mall.mapper.CategoryMapper;
import com.example.mall.mapper.GoodsMapper;
import com.example.mall.mapper.GoodsSkuMapper;
import com.example.mall.service.AdminProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class AdminProductServiceImpl extends ServiceImpl<GoodsMapper, Goods> implements AdminProductService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private GoodsSkuMapper goodsSkuMapper;

    @Override
    public IPage<Goods> getGoodsPage(PageDTO pageDTO, String keyword, Long categoryId, Integer status) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Goods::getName, keyword)
                    .or().like(Goods::getDescription, keyword);
        }
        if (categoryId != null) {
            wrapper.eq(Goods::getCategoryId, categoryId);
        }
        if (status != null) {
            wrapper.eq(Goods::getStatus, status);
        }
        wrapper.orderByDesc(Goods::getCreateTime);
        return page(new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize()), wrapper);
    }

    @Override
    public void addGoods(Goods goods) {
        goods.setStatus(1);
        goods.setSales(0);
        save(goods);
    }

    @Override
    public void updateGoods(Goods goods) {
        updateById(goods);
    }

    @Override
    public void deleteGoods(Long id) {
        removeById(id);
        LambdaQueryWrapper<GoodsSku> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GoodsSku::getGoodsId, id);
        goodsSkuMapper.delete(wrapper);
    }

    @Override
    public void updateGoodsStatus(Long id, Integer status) {
        Goods goods = new Goods();
        goods.setId(id);
        goods.setStatus(status);
        updateById(goods);
    }

    @Override
    public void reviewGoods(Long id, Integer reviewStatus, String remark) {
        Goods goods = new Goods();
        goods.setId(id);
        goods.setReviewStatus(reviewStatus);
        goods.setReviewRemark(remark);
        goods.setStatus(reviewStatus != null && reviewStatus == 1 ? 1 : 0);
        updateById(goods);
    }

    @Override
    public IPage<Category> getCategoryPage(PageDTO pageDTO, String keyword) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Category::getName, keyword);
        }
        wrapper.orderByAsc(Category::getSort);
        return categoryMapper.selectPage(new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize()), wrapper);
    }

    @Override
    public List<Category> getCategoryTree() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getStatus, 0)
                .orderByAsc(Category::getSort);
        List<Category> all = categoryMapper.selectList(wrapper);
        return buildCategoryTree(all, 0L);
    }

    private List<Category> buildCategoryTree(List<Category> all, Long parentId) {
        List<Category> tree = new ArrayList<>();
        for (Category category : all) {
            if ((parentId == null || parentId == 0L) && category.getParentId() == null) {
                List<Category> children = buildCategoryTree(all, category.getId());
                category.setChildren(children);
                category.setLevel(1);
                tree.add(category);
            } else if (parentId != null && parentId.equals(category.getParentId())) {
                List<Category> children = buildCategoryTree(all, category.getId());
                category.setChildren(children);
                if (children.isEmpty()) {
                    category.setLevel(3);
                } else {
                    category.setLevel(2);
                }
                tree.add(category);
            }
        }
        return tree;
    }

    @Override
    public void addCategory(Category category) {
        category.setStatus(0);
        categoryMapper.insert(category);
    }

    @Override
    public void updateCategory(Category category) {
        categoryMapper.updateById(category);
    }

    @Override
    public void deleteCategory(Long id) {
        categoryMapper.deleteById(id);
    }

    @Override
    public Category getCategoryById(Long id) {
        return categoryMapper.selectById(id);
    }

    @Override
    public List<GoodsSku> getGoodsSkuList(Long goodsId) {
        LambdaQueryWrapper<GoodsSku> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GoodsSku::getGoodsId, goodsId)
                .eq(GoodsSku::getStatus, 0)
                .orderByAsc(GoodsSku::getId);
        return goodsSkuMapper.selectList(wrapper);
    }

    @Override
    public void addGoodsSku(GoodsSku sku) {
        sku.setStatus(0);
        sku.setSales(0);
        goodsSkuMapper.insert(sku);
    }

    @Override
    public void updateGoodsSku(GoodsSku sku) {
        goodsSkuMapper.updateById(sku);
    }

    @Override
    public void deleteGoodsSku(Long id) {
        goodsSkuMapper.deleteById(id);
    }

    @Override
    public void batchAddSku(Long goodsId, List<GoodsSku> skuList) {
        LambdaQueryWrapper<GoodsSku> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GoodsSku::getGoodsId, goodsId);
        goodsSkuMapper.delete(wrapper);

        if (skuList != null && !skuList.isEmpty()) {
            for (GoodsSku sku : skuList) {
                sku.setGoodsId(goodsId);
                sku.setStatus(0);
                sku.setSales(0);
                goodsSkuMapper.insert(sku);
            }
        }
    }
}
