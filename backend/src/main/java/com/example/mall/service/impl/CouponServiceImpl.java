package com.example.mall.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mall.common.BizException;
import com.example.mall.common.ResultCode;
import com.example.mall.dto.CouponUseDTO;
import com.example.mall.entity.Coupon;
import com.example.mall.entity.User;
import com.example.mall.entity.UserCoupon;
import com.example.mall.mapper.CouponMapper;
import com.example.mall.mapper.UserCouponMapper;
import com.example.mall.service.CouponService;
import com.example.mall.vo.CouponVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CouponServiceImpl extends ServiceImpl<CouponMapper, Coupon> implements CouponService {

    @Autowired
    private UserCouponMapper userCouponMapper;

    @Override
    public Page<CouponVO> getCouponList(Integer pageNum, Integer pageSize) {
        Page<Coupon> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Coupon::getStatus, 1);
        wrapper.orderByDesc(Coupon::getCreateTime);
        this.page(page, wrapper);

        Page<CouponVO> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        List<CouponVO> voList = new ArrayList<>();
        for (Coupon coupon : page.getRecords()) {
            CouponVO vo = convertToCouponVO(coupon);
            vo.setRemainCount(coupon.getTotalCount() - coupon.getReceivedCount());
            voList.add(vo);
        }
        result.setRecords(voList);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void receiveCoupon(Long couponId) {
        User user = getCurrentUser();
        if (user == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }

        Coupon coupon = this.getById(couponId);
        if (coupon == null) {
            throw new BizException("优惠券不存在");
        }
        if (coupon.getStatus() != 1) {
            throw new BizException("优惠券已过期或未开始");
        }
        if (coupon.getReceivedCount() >= coupon.getTotalCount()) {
            throw new BizException("优惠券已被领完");
        }

        long count = userCouponMapper.selectCount(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, user.getId())
                .eq(UserCoupon::getCouponId, couponId));
        if (count >= coupon.getLimitPerUser()) {
            throw new BizException("您已达到该优惠券的领取上限");
        }

        int update = this.baseMapper.update(null, new LambdaUpdateWrapper<Coupon>()
                .eq(Coupon::getId, couponId)
                .apply("total_count > received_count")
                .setSql("received_count = received_count + 1"));
        if (update == 0) {
            throw new BizException("优惠券已被领完");
        }

        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(user.getId());
        userCoupon.setCouponId(couponId);
        userCoupon.setCouponName(coupon.getName());
        userCoupon.setCouponType(String.valueOf(coupon.getType()));
        userCoupon.setStatus(0);
        userCoupon.setStartTime(coupon.getStartTime() != null ? coupon.getStartTime().toString() : null);
        userCoupon.setEndTime(coupon.getEndTime() != null ? coupon.getEndTime().toString() : null);
        userCouponMapper.insert(userCoupon);
    }

    @Override
    public Page<CouponVO> getMyCouponList(Integer status, Integer pageNum, Integer pageSize) {
        User user = getCurrentUser();
        if (user == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }

        Page<UserCoupon> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCoupon::getUserId, user.getId());
        if (status != null) {
            wrapper.eq(UserCoupon::getStatus, status);
        }
        wrapper.orderByDesc(UserCoupon::getCreateTime);
        userCouponMapper.selectPage(page, wrapper);

        List<Long> couponIds = page.getRecords().stream()
                .map(UserCoupon::getCouponId)
                .distinct()
                .collect(Collectors.toList());

        java.util.Map<Long, Coupon> couponMap = new java.util.HashMap<>();
        if (!couponIds.isEmpty()) {
            List<Coupon> coupons = this.listByIds(couponIds);
            couponMap = coupons.stream()
                    .collect(Collectors.toMap(Coupon::getId, c -> c, (c1, c2) -> c1));
        }

        Page<CouponVO> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        List<CouponVO> voList = new ArrayList<>();
        for (UserCoupon userCoupon : page.getRecords()) {
            Coupon coupon = couponMap.get(userCoupon.getCouponId());
            if (coupon != null) {
                CouponVO vo = convertToCouponVO(coupon);
                vo.setUserCouponId(userCoupon.getId());
                vo.setUserCouponStatus(userCoupon.getStatus());
                vo.setUserCouponStatusDesc(getUserCouponStatusDesc(userCoupon.getStatus()));
                voList.add(vo);
            }
        }
        result.setRecords(voList);
        return result;
    }

    @Override
    public List<CouponVO> getAvailableCoupons(BigDecimal orderAmount) {
        User user = getCurrentUser();
        if (user == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }

        List<UserCoupon> userCoupons = userCouponMapper.selectList(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, user.getId())
                .eq(UserCoupon::getStatus, 0));

        List<Long> couponIds = userCoupons.stream()
                .map(UserCoupon::getCouponId)
                .distinct()
                .collect(Collectors.toList());
        if (couponIds.isEmpty()) {
            return new ArrayList<>();
        }

        List<Coupon> coupons = this.list(new LambdaQueryWrapper<Coupon>()
                .in(Coupon::getId, couponIds)
                .le(Coupon::getMinAmount, orderAmount));

        java.util.Map<Long, UserCoupon> userCouponMap = userCoupons.stream()
                .collect(Collectors.toMap(UserCoupon::getCouponId, c -> c, (c1, c2) -> c1));

        List<CouponVO> voList = new ArrayList<>();
        for (Coupon coupon : coupons) {
            CouponVO vo = convertToCouponVO(coupon);
            UserCoupon userCoupon = userCouponMap.get(coupon.getId());
            if (userCoupon != null) {
                vo.setUserCouponId(userCoupon.getId());
            }
            voList.add(vo);
        }
        return voList;
    }

    @Override
    public BigDecimal calculateDiscount(CouponUseDTO couponUseDTO) {
        User user = getCurrentUser();
        if (user == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }

        UserCoupon userCoupon = userCouponMapper.selectById(couponUseDTO.getUserCouponId());
        if (userCoupon == null || !userCoupon.getUserId().equals(user.getId()) || userCoupon.getStatus() != 0) {
            throw new BizException("优惠券不可用");
        }

        Coupon coupon = this.getById(userCoupon.getCouponId());
        if (coupon == null) {
            throw new BizException("优惠券不存在");
        }

        if (coupon.getMinAmount().compareTo(couponUseDTO.getOrderAmount()) > 0) {
            throw new BizException("订单金额未达到优惠券使用门槛");
        }

        if (coupon.getUseScope() == 2 && couponUseDTO.getCategoryIds() != null && !couponUseDTO.getCategoryIds().isEmpty()) {
            List<Long> couponCategoryIds = Arrays.stream(coupon.getCategoryIds().split(","))
                    .map(Long::parseLong)
                    .collect(Collectors.toList());
            boolean match = couponUseDTO.getCategoryIds().stream().anyMatch(couponCategoryIds::contains);
            if (!match) {
                throw new BizException("该优惠券不适用于所选商品分类");
            }
        }

        if (coupon.getUseScope() == 3 && couponUseDTO.getGoodsIds() != null && !couponUseDTO.getGoodsIds().isEmpty()) {
            List<Long> couponGoodsIds = Arrays.stream(coupon.getGoodsIds().split(","))
                    .map(Long::parseLong)
                    .collect(Collectors.toList());
            boolean match = couponUseDTO.getGoodsIds().stream().anyMatch(couponGoodsIds::contains);
            if (!match) {
                throw new BizException("该优惠券不适用于所选商品");
            }
        }

        if (coupon.getType() == 1) {
            return coupon.getDiscountAmount();
        } else if (coupon.getType() == 2) {
            return couponUseDTO.getOrderAmount().multiply(BigDecimal.ONE.subtract(coupon.getDiscountRate()));
        } else {
            return coupon.getDiscountAmount();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void useCoupon(Long userCouponId, Long orderId) {
        userCouponMapper.update(null, new LambdaUpdateWrapper<UserCoupon>()
                .eq(UserCoupon::getId, userCouponId)
                .set(UserCoupon::getStatus, 1)
                .set(UserCoupon::getUsedTime, LocalDateTime.now())
                .set(UserCoupon::getOrderId, orderId));

        UserCoupon userCoupon = userCouponMapper.selectById(userCouponId);
        if (userCoupon != null) {
            this.baseMapper.update(null, new LambdaUpdateWrapper<Coupon>()
                    .eq(Coupon::getId, userCoupon.getCouponId())
                    .setSql("used_count = used_count + 1"));
        }
    }

    private CouponVO convertToCouponVO(Coupon coupon) {
        CouponVO vo = new CouponVO();
        BeanUtils.copyProperties(coupon, vo);
        vo.setTypeDesc(getCouponTypeDesc(coupon.getType()));
        vo.setUseScopeDesc(getUseScopeDesc(coupon.getUseScope()));
        vo.setStatusDesc(getCouponStatusDesc(coupon.getStatus()));
        return vo;
    }

    private String getCouponTypeDesc(Integer type) {
        if (type == null) return "";
        switch (type) {
            case 1: return "满减券";
            case 2: return "折扣券";
            case 3: return "无门槛券";
            default: return "";
        }
    }

    private String getUseScopeDesc(Integer scope) {
        if (scope == null) return "";
        switch (scope) {
            case 1: return "全场通用";
            case 2: return "指定分类";
            case 3: return "指定商品";
            default: return "";
        }
    }

    private String getCouponStatusDesc(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 0: return "未开始";
            case 1: return "进行中";
            case 2: return "已结束";
            default: return "";
        }
    }

    private String getUserCouponStatusDesc(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 0: return "未使用";
            case 1: return "已使用";
            case 2: return "已过期";
            default: return "";
        }
    }

    private User getCurrentUser() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return null;
        }
        HttpServletRequest request = attributes.getRequest();
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return null;
        }
        User user = new User();
        user.setId(userId);
        return user;
    }
}
