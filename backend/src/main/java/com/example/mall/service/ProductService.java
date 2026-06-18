package com.example.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.mall.dto.ProductQueryDTO;
import com.example.mall.entity.Product;
import com.example.mall.vo.ProductListVO;
import com.example.mall.vo.ProductVO;

public interface ProductService extends IService<Product> {

    Page<ProductListVO> getProductPage(ProductQueryDTO queryDTO);

    ProductVO getProductDetail(Long id);
}
