package com.example.mall.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mall.common.BizException;
import com.example.mall.common.ResultCode;
import com.example.mall.dto.CartAddDTO;
import com.example.mall.dto.CartUpdateDTO;
import com.example.mall.entity.Product;
import com.example.mall.entity.ProductSku;
import com.example.mall.entity.ShoppingCart;
import com.example.mall.mapper.ShoppingCartMapper;
import com.example.mall.service.CartService;
import com.example.mall.service.ProductService;
import com.example.mall.service.ProductSkuService;
import com.example.mall.vo.CartVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CartServiceImpl extends ServiceImpl<ShoppingCartMapper, ShoppingCart> implements CartService {

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductSkuService productSkuService;

    @Override
    public void addToCart(Long userId, CartAddDTO cartAddDTO) {
        Product product = productService.getById(cartAddDTO.getProductId());
        if (product == null || product.getStatus() != 1) {
            throw new BizException("商品不存在或已下架");
        }

        // 自动获取SKU：如果未传skuId，则取该商品的第一个可用SKU
        Long skuId = cartAddDTO.getSkuId();
        ProductSku sku;
        if (skuId == null) {
            LambdaQueryWrapper<ProductSku> skuWrapper = new LambdaQueryWrapper<>();
            skuWrapper.eq(ProductSku::getProductId, cartAddDTO.getProductId());
            skuWrapper.eq(ProductSku::getStatus, 1);
            skuWrapper.last("LIMIT 1");
            sku = productSkuService.getOne(skuWrapper);
            if (sku == null) {
                throw new BizException("商品暂无可用规格");
            }
            skuId = sku.getId();
        } else {
            sku = productSkuService.getById(skuId);
            if (sku == null || sku.getStatus() != 1) {
                throw new BizException("商品规格不存在或已下架");
            }
        }

        if (sku.getStock() != null && sku.getStock() < cartAddDTO.getQuantity()) {
            throw new BizException("库存不足");
        }

        LambdaQueryWrapper<ShoppingCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShoppingCart::getUserId, userId);
        wrapper.eq(ShoppingCart::getProductId, cartAddDTO.getProductId());
        wrapper.eq(ShoppingCart::getSkuId, skuId);
        ShoppingCart existingCart = this.getOne(wrapper);

        if (existingCart != null) {
            int newQuantity = existingCart.getQuantity() + cartAddDTO.getQuantity();
            if (sku.getStock() < newQuantity) {
                throw new BizException("库存不足");
            }
            LambdaUpdateWrapper<ShoppingCart> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(ShoppingCart::getId, existingCart.getId());
            updateWrapper.set(ShoppingCart::getQuantity, newQuantity);
            this.update(updateWrapper);
        } else {
            ShoppingCart cart = new ShoppingCart();
            cart.setUserId(userId);
            cart.setProductId(cartAddDTO.getProductId());
            cart.setSkuId(skuId);
            cart.setProductName(product.getName());
            cart.setProductImage(product.getMainImage());
            cart.setPrice(sku.getPrice());
            cart.setQuantity(cartAddDTO.getQuantity());
            cart.setSelected(1);

            if (StringUtils.hasText(sku.getSpecs())) {
                try {
                    Map<String, String> specsMap = JSON.parseObject(sku.getSpecs(), new TypeReference<Map<String, String>>() {});
                    StringBuilder specsText = new StringBuilder();
                    specsMap.forEach((k, v) -> specsText.append(k).append(":").append(v).append(" "));
                    cart.setSkuSpecs(specsText.toString().trim());
                } catch (Exception e) {
                    log.error("解析SKU规格失败", e);
                }
            }

            this.save(cart);
        }
    }

    @Override
    public void updateCart(Long userId, CartUpdateDTO cartUpdateDTO) {
        ShoppingCart cart = this.getById(cartUpdateDTO.getId());
        if (cart == null) {
            throw new BizException("购物车记录不存在");
        }
        if (!cart.getUserId().equals(userId)) {
            throw new BizException("无权操作此购物车记录");
        }

        ProductSku sku = productSkuService.getById(cart.getSkuId());
        if (sku != null && sku.getStock() < cartUpdateDTO.getQuantity()) {
            throw new BizException("库存不足");
        }

        LambdaUpdateWrapper<ShoppingCart> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ShoppingCart::getId, cartUpdateDTO.getId());
        if (cartUpdateDTO.getQuantity() != null) {
            updateWrapper.set(ShoppingCart::getQuantity, cartUpdateDTO.getQuantity());
        }
        if (cartUpdateDTO.getSelected() != null) {
            updateWrapper.set(ShoppingCart::getSelected, cartUpdateDTO.getSelected());
        }
        this.update(updateWrapper);
    }

    @Override
    public void deleteCart(Long userId, List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return;
        }
        LambdaQueryWrapper<ShoppingCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShoppingCart::getUserId, userId);
        wrapper.in(ShoppingCart::getId, ids);
        this.remove(wrapper);
    }

    @Override
    public List<CartVO> getCartList(Long userId) {
        LambdaQueryWrapper<ShoppingCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShoppingCart::getUserId, userId);
        wrapper.orderByDesc(ShoppingCart::getCreateTime);

        List<ShoppingCart> cartList = this.list(wrapper);
        if (CollectionUtils.isEmpty(cartList)) {
            return new ArrayList<>();
        }

        return cartList.stream().map(cart -> {
            CartVO vo = new CartVO();
            BeanUtils.copyProperties(cart, vo);
            // 设置前端别名
            vo.setName(cart.getProductName());
            vo.setImage(cart.getProductImage());
            vo.setSpec(cart.getSkuSpecs());
            vo.setSubtotal(cart.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity())));
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public void selectCart(Long userId, List<Long> ids, Integer selected) {
        if (userId == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }
        LambdaUpdateWrapper<ShoppingCart> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ShoppingCart::getUserId, userId);
        if (!CollectionUtils.isEmpty(ids)) {
            updateWrapper.in(ShoppingCart::getId, ids);
        }
        updateWrapper.set(ShoppingCart::getSelected, selected);
        this.update(updateWrapper);
    }
}
