package com.example.mall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mall.common.Result;
import com.example.mall.entity.Coupon;
import com.example.mall.mapper.CouponMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/coupon")
public class AdminCouponController {

    @Autowired
    private CouponMapper couponMapper;

    @GetMapping("/list")
    public Result<Page<Coupon>> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                     @RequestParam(defaultValue = "10") Integer pageSize,
                                     @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<Coupon>().orderByDesc(Coupon::getCreateTime);
        if (status != null) {
            wrapper.eq(Coupon::getStatus, status);
        }
        return Result.success(couponMapper.selectPage(new Page<>(pageNum, pageSize), wrapper));
    }

    @PostMapping
    public Result<Void> add(@RequestBody Coupon coupon) {
        coupon.setId(null);
        if (coupon.getStatus() == null) coupon.setStatus(1);
        couponMapper.insert(coupon);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Coupon coupon) {
        couponMapper.updateById(coupon);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        couponMapper.deleteById(id);
        return Result.success();
    }
}
