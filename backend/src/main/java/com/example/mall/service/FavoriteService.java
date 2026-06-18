package com.example.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.mall.entity.ProductFavorite;
import com.example.mall.vo.FavoriteVO;

public interface FavoriteService extends IService<ProductFavorite> {

    void addFavorite(Long userId, Long productId);

    void removeFavorite(Long userId, Long productId);

    void toggleFavorite(Long userId, Long productId);

    Page<FavoriteVO> getFavoritePage(Long userId, Integer pageNum, Integer pageSize);

    boolean isFavorite(Long userId, Long productId);
}
