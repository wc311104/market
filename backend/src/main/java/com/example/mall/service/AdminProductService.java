package com.example.mall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.mall.dto.PageDTO;
import com.example.mall.entity.Category;
import com.example.mall.entity.Goods;
import com.example.mall.entity.GoodsSku;

import java.util.List;

public interface AdminProductService extends IService<Goods> {

    IPage<Goods> getGoodsPage(PageDTO pageDTO, String keyword, Long categoryId, Integer status);

    void addGoods(Goods goods);

    void updateGoods(Goods goods);

    void deleteGoods(Long id);

    void updateGoodsStatus(Long id, Integer status);

    void reviewGoods(Long id, Integer reviewStatus, String remark);

    IPage<Category> getCategoryPage(PageDTO pageDTO, String keyword);

    List<Category> getCategoryTree();

    void addCategory(Category category);

    void updateCategory(Category category);

    void deleteCategory(Long id);

    Category getCategoryById(Long id);

    List<GoodsSku> getGoodsSkuList(Long goodsId);

    void addGoodsSku(GoodsSku sku);

    void updateGoodsSku(GoodsSku sku);

    void deleteGoodsSku(Long id);

    void batchAddSku(Long goodsId, List<GoodsSku> skuList);
}
