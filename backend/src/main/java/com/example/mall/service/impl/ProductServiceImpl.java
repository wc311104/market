package com.example.mall.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mall.dto.ProductQueryDTO;
import com.example.mall.entity.Product;
import com.example.mall.entity.ProductSku;
import com.example.mall.mapper.ProductMapper;
import com.example.mall.service.ProductService;
import com.example.mall.service.ProductSkuService;
import com.example.mall.vo.ProductListVO;
import com.example.mall.vo.ProductSkuVO;
import com.example.mall.vo.ProductVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Autowired
    private ProductSkuService productSkuService;

    @Override
    public Page<ProductListVO> getProductPage(ProductQueryDTO queryDTO) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1);

        if (StringUtils.hasText(queryDTO.getKeyword())) {
            wrapper.and(w -> w.like(Product::getName, queryDTO.getKeyword())
                    .or().like(Product::getSubtitle, queryDTO.getKeyword()));
        }

        if (queryDTO.getCategoryId() != null) {
            wrapper.eq(Product::getCategoryId, queryDTO.getCategoryId());
        }
        if (queryDTO.getCategoryId2() != null) {
            wrapper.eq(Product::getCategoryId2, queryDTO.getCategoryId2());
        }
        if (queryDTO.getCategoryId3() != null) {
            wrapper.eq(Product::getCategoryId3, queryDTO.getCategoryId3());
        }

        if (queryDTO.getMinPrice() != null) {
            wrapper.ge(Product::getPrice, queryDTO.getMinPrice());
        }
        if (queryDTO.getMaxPrice() != null) {
            wrapper.le(Product::getPrice, queryDTO.getMaxPrice());
        }

        if (queryDTO.getIsNew() != null) {
            wrapper.eq(Product::getIsNew, queryDTO.getIsNew());
        }
        if (queryDTO.getIsHot() != null) {
            wrapper.eq(Product::getIsHot, queryDTO.getIsHot());
        }
        if (queryDTO.getIsRecommend() != null) {
            wrapper.eq(Product::getIsRecommend, queryDTO.getIsRecommend());
        }

        // 兼容前端传参：sort字段可能包含 type-direction 格式
        String sortType = queryDTO.getSortType();
        String sortDirection = queryDTO.getSortDirection();
        if (!StringUtils.hasText(sortType)) {
            sortType = queryDTO.getSort();
        }
        // 解析 "price-asc" / "price-desc" 格式
        if (StringUtils.hasText(sortType) && sortType.contains("-")) {
            String[] parts = sortType.split("-");
            sortType = parts[0];
            sortDirection = parts.length > 1 ? parts[1] : "desc";
        }
        boolean isAsc = "asc".equalsIgnoreCase(sortDirection);

        if ("sales".equals(sortType)) {
            if (isAsc) {
                wrapper.orderByAsc(Product::getSales);
            } else {
                wrapper.orderByDesc(Product::getSales);
            }
        } else if ("price".equals(sortType)) {
            if (isAsc) {
                wrapper.orderByAsc(Product::getPrice);
            } else {
                wrapper.orderByDesc(Product::getPrice);
            }
        } else if ("new".equals(sortType)) {
            if (isAsc) {
                wrapper.orderByAsc(Product::getCreateTime);
            } else {
                wrapper.orderByDesc(Product::getCreateTime);
            }
        } else {
            wrapper.orderByDesc(Product::getSort, Product::getSales, Product::getCreateTime);
        }

        Page<Product> productPage = this.page(new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize()), wrapper);

        Page<ProductListVO> resultPage = new Page<>(productPage.getCurrent(), productPage.getSize(), productPage.getTotal());
        List<ProductListVO> voList = productPage.getRecords().stream().map(product -> {
            ProductListVO vo = new ProductListVO();
            BeanUtils.copyProperties(product, vo);
            return vo;
        }).collect(Collectors.toList());
        resultPage.setRecords(voList);

        return resultPage;
    }

    @Override
    public ProductVO getProductDetail(Long id) {
        Product product = this.getById(id);
        if (product == null || product.getStatus() != 1) {
            return null;
        }

        ProductVO productVO = new ProductVO();
        BeanUtils.copyProperties(product, productVO);

        if (StringUtils.hasText(product.getSubImages())) {
            productVO.setSubImages(Arrays.asList(product.getSubImages().split(",")));
        }

        List<ProductSku> skuList = productSkuService.list(new LambdaQueryWrapper<ProductSku>()
                .eq(ProductSku::getProductId, id)
                .eq(ProductSku::getStatus, 1));

        if (!CollectionUtils.isEmpty(skuList)) {
            List<ProductSkuVO> skuVOList = skuList.stream().map(sku -> {
                ProductSkuVO skuVO = new ProductSkuVO();
                BeanUtils.copyProperties(sku, skuVO);
                if (StringUtils.hasText(sku.getSpecs())) {
                    try {
                        Map<String, String> specsMap = JSON.parseObject(sku.getSpecs(), new TypeReference<Map<String, String>>() {});
                        skuVO.setSpecs(specsMap);
                        StringBuilder specsText = new StringBuilder();
                        specsMap.forEach((k, v) -> specsText.append(k).append(":").append(v).append(" "));
                        skuVO.setSpecsText(specsText.toString().trim());
                    } catch (Exception e) {
                        log.error("解析SKU规格失败", e);
                    }
                }
                return skuVO;
            }).collect(Collectors.toList());
            productVO.setSkuList(skuVOList);
        }

        LambdaUpdateWrapper<Product> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Product::getId, id);
        updateWrapper.setSql("sales = sales + 1");
        this.update(updateWrapper);

        return productVO;
    }
}
