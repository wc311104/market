package com.example.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mall.common.BizException;
import com.example.mall.common.ResultCode;
import com.example.mall.entity.Product;
import com.example.mall.entity.ProductFavorite;
import com.example.mall.mapper.ProductFavoriteMapper;
import com.example.mall.service.FavoriteService;
import com.example.mall.service.ProductService;
import com.example.mall.vo.FavoriteVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class FavoriteServiceImpl extends ServiceImpl<ProductFavoriteMapper, ProductFavorite> implements FavoriteService {

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductFavoriteMapper productFavoriteMapper;

    @Override
    public void addFavorite(Long userId, Long productId) {
        Product product = productService.getById(productId);
        if (product == null || product.getStatus() != 1) {
            throw new BizException("商品不存在或已下架");
        }

        // 使用 count 方法检查是否已收藏，count 会自动处理 @TableLogic
        long count = this.count(new LambdaQueryWrapper<ProductFavorite>()
                .eq(ProductFavorite::getUserId, userId)
                .eq(ProductFavorite::getProductId, productId));

        if (count > 0) {
            // 已收藏，直接返回
            return;
        }

        ProductFavorite favorite = new ProductFavorite();
        favorite.setUserId(userId);
        favorite.setProductId(productId);
        favorite.setProductName(product.getName());
        favorite.setProductImage(product.getMainImage());

        // 处理唯一键冲突（数据库中有已删除的记录）
        try {
            this.save(favorite);
        } catch (org.springframework.dao.DuplicateKeyException e) {
            // 唯一键冲突，说明存在已删除的记录，需要恢复它
            log.debug("检测到已删除的收藏记录，正在恢复: userId={}, productId={}", userId, productId);

            // 使用自定义 SQL 恢复已删除记录（绕过 @TableLogic）
            int updated = productFavoriteMapper.restoreDeleted(userId, productId, product.getName(), product.getMainImage());
            
            if (updated > 0) {
                log.info("已恢复收藏记录: userId={}, productId={}", userId, productId);
            } else {
                log.warn("恢复收藏记录失败: userId={}, productId={}", userId, productId);
                throw new BizException("收藏操作失败");
            }
        }
    }

    @Override
    public void removeFavorite(Long userId, Long productId) {
        LambdaQueryWrapper<ProductFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductFavorite::getUserId, userId);
        wrapper.eq(ProductFavorite::getProductId, productId);
        this.remove(wrapper);
    }

    @Override
    public void toggleFavorite(Long userId, Long productId) {
        Product product = productService.getById(productId);
        if (product == null || product.getStatus() != 1) {
            throw new BizException("商品不存在或已下架");
        }

        LambdaQueryWrapper<ProductFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductFavorite::getUserId, userId);
        wrapper.eq(ProductFavorite::getProductId, productId);
        ProductFavorite existing = this.getOne(wrapper);

        if (existing != null) {
            this.removeById(existing.getId());
        } else {
            ProductFavorite favorite = new ProductFavorite();
            favorite.setUserId(userId);
            favorite.setProductId(productId);
            favorite.setProductName(product.getName());
            favorite.setProductImage(product.getMainImage());
            this.save(favorite);
        }
    }

    @Override
    public Page<FavoriteVO> getFavoritePage(Long userId, Integer pageNum, Integer pageSize) {
        if (userId == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }

        log.info("查询收藏列表: userId={}, pageNum={}, pageSize={}", userId, pageNum, pageSize);

        LambdaQueryWrapper<ProductFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductFavorite::getUserId, userId);
        wrapper.orderByDesc(ProductFavorite::getCreateTime);

        Page<ProductFavorite> page = this.page(new Page<>(pageNum, pageSize), wrapper);
        log.info("原始收藏记录数: {}", page.getTotal());

        List<ProductFavorite> favorites = page.getRecords();

        // 如果没有收藏记录，返回空分页
        if (favorites.isEmpty()) {
            log.info("用户没有收藏记录");
            return new Page<>(pageNum, pageSize, 0);
        }

        List<Long> productIds = favorites.stream()
                .map(ProductFavorite::getProductId)
                .collect(Collectors.toList());

        log.info("查询商品信息，productIds: {}", productIds);
        List<Product> products = productService.listByIds(productIds);
        Map<Long, Product> productMap = products.stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        List<FavoriteVO> voList = new ArrayList<>();
        for (ProductFavorite favorite : favorites) {
            FavoriteVO vo = new FavoriteVO();
            BeanUtils.copyProperties(favorite, vo);

            Product product = productMap.get(favorite.getProductId());
            if (product != null) {
                vo.setProductPrice(product.getPrice());
                // 从商品表获取最新图片，覆盖旧的/upload路径
                String img = product.getMainImage();
                if (img != null && !img.isEmpty() && !img.startsWith("/upload/")) {
                    vo.setProductImage(img);
                }
                log.debug("收藏商品: productId={}, name={}, price={}, image={}",
                        favorite.getProductId(), product.getName(), product.getPrice(), img);
            } else {
                log.warn("商品不存在: productId={}", favorite.getProductId());
            }

            voList.add(vo);
        }

        Page<FavoriteVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(voList);

        log.info("返回收藏列表: 总数={}, 当前页数据量={}", voPage.getTotal(), voList.size());
        return voPage;
    }

    @Override
    public boolean isFavorite(Long userId, Long productId) {
        if (userId == null || productId == null) {
            return false;
        }
        LambdaQueryWrapper<ProductFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductFavorite::getUserId, userId);
        wrapper.eq(ProductFavorite::getProductId, productId);
        return this.count(wrapper) > 0;
    }
}
