package com.example.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.mall.dto.CouponUseDTO;
import com.example.mall.entity.Coupon;
import com.example.mall.vo.CouponVO;

import java.math.BigDecimal;
import java.util.List;

public interface CouponService extends IService<Coupon> {

    Page<CouponVO> getCouponList(Integer pageNum, Integer pageSize);

    void receiveCoupon(Long couponId);

    Page<CouponVO> getMyCouponList(Integer status, Integer pageNum, Integer pageSize);

    List<CouponVO> getAvailableCoupons(BigDecimal orderAmount);

    BigDecimal calculateDiscount(CouponUseDTO couponUseDTO);

    void useCoupon(Long userCouponId, Long orderId);
}
