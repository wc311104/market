package com.example.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.mall.dto.CartAddDTO;
import com.example.mall.dto.CartUpdateDTO;
import com.example.mall.entity.ShoppingCart;
import com.example.mall.vo.CartVO;

import java.util.List;

public interface CartService extends IService<ShoppingCart> {

    void addToCart(Long userId, CartAddDTO cartAddDTO);

    void updateCart(Long userId, CartUpdateDTO cartUpdateDTO);

    void deleteCart(Long userId, List<Long> ids);

    List<CartVO> getCartList(Long userId);

    void selectCart(Long userId, List<Long> ids, Integer selected);
}
