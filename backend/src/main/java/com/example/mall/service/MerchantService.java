package com.example.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mall.common.BizException;
import com.example.mall.common.ResultCode;
import com.example.mall.entity.Merchant;
import com.example.mall.mapper.MerchantMapper;
import com.example.mall.utils.AuthContext;
import com.example.mall.utils.JwtUtil;
import com.example.mall.utils.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class MerchantService extends ServiceImpl<MerchantMapper, Merchant> {

    @Autowired
    private JwtUtil jwtUtil;

    public Map<String, Object> register(Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        if (isBlank(username) || isBlank(password)) {
            throw new BizException("username and password are required");
        }
        long exists = count(new LambdaQueryWrapper<Merchant>().eq(Merchant::getUsername, username));
        if (exists > 0) {
            throw new BizException("merchant username already exists");
        }
        Merchant merchant = new Merchant();
        merchant.setUsername(username);
        merchant.setPassword(PasswordUtil.encode(password));
        merchant.setStoreName(isBlank(body.get("storeName")) ? username + " Store" : body.get("storeName"));
        merchant.setPhone(body.get("phone"));
        merchant.setEmail(body.get("email"));
        merchant.setDescription(body.get("description"));
        merchant.setStatus(0);
        save(merchant);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", merchant.getId());
        data.put("status", merchant.getStatus());
        data.put("message", "registered, waiting for approval");
        return data;
    }

    public Map<String, Object> login(Map<String, String> body) {
        Merchant merchant = getOne(new LambdaQueryWrapper<Merchant>().eq(Merchant::getUsername, body.get("username")));
        if (merchant == null || !PasswordUtil.matches(body.get("password"), merchant.getPassword())) {
            throw new BizException(ResultCode.USER_PASSWORD_ERROR);
        }
        if (merchant.getStatus() == null || merchant.getStatus() == 0) {
            throw new BizException("merchant account is waiting for approval");
        }
        if (merchant.getStatus() == 2) {
            throw new BizException("merchant account is disabled");
        }
        Map<String, Object> data = toPublicMap(merchant);
        data.put("token", jwtUtil.generateToken(merchant.getId(), merchant.getUsername(), "MERCHANT"));
        data.put("tokenPrefix", jwtUtil.getPrefix());
        return data;
    }

    public Merchant currentMerchant() {
        AuthContext.requireRole("MERCHANT");
        Merchant merchant = getById(AuthContext.getUserId());
        if (merchant == null) {
            throw new BizException("merchant not found");
        }
        return merchant;
    }

    public Map<String, Object> info() {
        return toPublicMap(currentMerchant());
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateInfo(Map<String, String> body) {
        Merchant merchant = currentMerchant();
        if (body.containsKey("storeName")) merchant.setStoreName(body.get("storeName"));
        if (body.containsKey("phone")) merchant.setPhone(body.get("phone"));
        if (body.containsKey("email")) merchant.setEmail(body.get("email"));
        if (body.containsKey("description")) merchant.setDescription(body.get("description"));
        if (body.containsKey("logo")) merchant.setLogo(body.get("logo"));
        updateById(merchant);
        return toPublicMap(merchant);
    }

    public Page<Merchant> pageMerchants(Integer pageNum, Integer pageSize, Integer status, String keyword) {
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<Merchant>().orderByDesc(Merchant::getCreateTime);
        if (status != null) {
            wrapper.eq(Merchant::getStatus, status);
        }
        if (!isBlank(keyword)) {
            wrapper.and(w -> w.like(Merchant::getUsername, keyword).or().like(Merchant::getStoreName, keyword));
        }
        return page(new Page<>(pageNum, pageSize), wrapper);
    }

    public void updateStatus(Long id, Integer status, String reason) {
        Merchant merchant = getById(id);
        if (merchant == null) {
            throw new BizException("merchant not found");
        }
        merchant.setStatus(status);
        merchant.setRejectReason(reason);
        updateById(merchant);
    }

    private Map<String, Object> toPublicMap(Merchant merchant) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", merchant.getId());
        data.put("username", merchant.getUsername());
        data.put("storeName", merchant.getStoreName());
        data.put("phone", merchant.getPhone());
        data.put("email", merchant.getEmail());
        data.put("description", merchant.getDescription());
        data.put("logo", merchant.getLogo());
        data.put("status", merchant.getStatus());
        data.put("rejectReason", merchant.getRejectReason());
        data.put("role", "MERCHANT");
        return data;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
