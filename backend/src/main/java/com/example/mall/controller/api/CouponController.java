package com.example.mall.controller.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mall.common.Result;
import com.example.mall.dto.CouponUseDTO;
import com.example.mall.service.CouponService;
import com.example.mall.vo.CouponVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Api(tags = "前台-优惠券接口")
@RestController
@RequestMapping("/coupon")
public class CouponController {

    @Autowired
    private CouponService couponService;

    @ApiOperation("优惠券列表")
    @GetMapping("/list")
    public Result<Page<CouponVO>> getCouponList(
            @ApiParam(value = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam(value = "每页数量", example = "10") @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<CouponVO> page = couponService.getCouponList(pageNum, pageSize);
        return Result.success(page);
    }

    @ApiOperation("领取优惠券")
    @PostMapping("/receive/{id}")
    public Result<Void> receiveCoupon(@ApiParam(value = "优惠券ID", required = true) @PathVariable Long id) {
        couponService.receiveCoupon(id);
        return Result.success();
    }

    @ApiOperation("我的优惠券")
    @GetMapping("/my")
    public Result<Page<CouponVO>> getMyCouponList(
            @ApiParam(value = "状态: 0-未使用, 1-已使用, 2-已过期") @RequestParam(required = false) Integer status,
            @ApiParam(value = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam(value = "每页数量", example = "10") @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<CouponVO> page = couponService.getMyCouponList(status, pageNum, pageSize);
        return Result.success(page);
    }

    @ApiOperation("获取可用优惠券")
    @GetMapping("/available")
    public Result<List<CouponVO>> getAvailableCoupons(
            @ApiParam(value = "订单金额", required = true) @RequestParam BigDecimal orderAmount) {
        List<CouponVO> list = couponService.getAvailableCoupons(orderAmount);
        return Result.success(list);
    }

    @ApiOperation("计算优惠券折扣金额")
    @PostMapping("/calculate")
    public Result<BigDecimal> calculateDiscount(@Validated @RequestBody CouponUseDTO couponUseDTO) {
        BigDecimal discount = couponService.calculateDiscount(couponUseDTO);
        return Result.success(discount);
    }
}
