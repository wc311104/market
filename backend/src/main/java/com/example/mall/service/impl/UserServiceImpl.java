package com.example.mall.service.impl;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mall.common.BizException;
import com.example.mall.common.ResultCode;
import com.example.mall.dto.LoginDTO;
import com.example.mall.dto.RegisterDTO;
import com.example.mall.entity.User;
import com.example.mall.mapper.UserMapper;
import com.example.mall.service.UserService;
import com.example.mall.utils.JwtUtil;
import com.example.mall.utils.PasswordUtil;
import com.example.mall.vo.LoginVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private JwtUtil jwtUtil;

    private static final String UPLOAD_DIR = "public/upload/";

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        User user = this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, loginDTO.getUsername()));

        if (user == null) {
            throw new BizException(ResultCode.USER_NOT_EXIST);
        }

        boolean passwordValid = false;
        try {
            passwordValid = PasswordUtil.matches(loginDTO.getPassword(), user.getPassword());
        } catch (Exception e) {
            // BCrypt验证失败，尝试MD5验证
        }
        if (!passwordValid) {
            // 尝试简单MD5验证（兼容旧数据）
            String md5Password = cn.hutool.crypto.SecureUtil.md5(loginDTO.getPassword());
            passwordValid = md5Password.equals(user.getPassword());
        }
        if (!passwordValid) {
            throw new BizException(ResultCode.USER_PASSWORD_ERROR);
        }

        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException(ResultCode.USER_DISABLED);
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        LoginVO loginVO = new LoginVO();
        BeanUtils.copyProperties(user, loginVO);
        loginVO.setToken(token);
        loginVO.setTokenPrefix(jwtUtil.getPrefix());
        

        return loginVO;
    }

    @Override
    public void register(RegisterDTO registerDTO) {
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            throw new BizException("两次密码输入不一致");
        }

        long count = this.count(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, registerDTO.getUsername()));
        if (count > 0) {
            throw new BizException(ResultCode.USER_ALREADY_EXIST);
        }

        User user = new User();
        BeanUtils.copyProperties(registerDTO, user);
        user.setPassword(PasswordUtil.encode(registerDTO.getPassword()));
        user.setStatus(1);
        if (user.getRole() == null) {
            user.setRole("user");
        }

        this.save(user);
    }

    @Override
    public User getCurrentUser() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }
        HttpServletRequest request = attributes.getRequest();
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }
        return this.getById(userId);
    }

    @Override
    public void logout() {
    }

    @Override
    public void updateUserInfo(User user) {
        User currentUser = getCurrentUser();
        if (StringUtils.hasText(user.getNickname())) {
            currentUser.setNickname(user.getNickname());
        }
        if (StringUtils.hasText(user.getPhone())) {
            currentUser.setPhone(user.getPhone());
        }
        if (StringUtils.hasText(user.getEmail())) {
            currentUser.setEmail(user.getEmail());
        }
        if (StringUtils.hasText(user.getAvatar())) {
            currentUser.setAvatar(user.getAvatar());
        }
        updateById(currentUser);
    }

    @Override
    public Map<String, String> generateCaptcha() {
        LineCaptcha captcha = CaptchaUtil.createLineCaptcha(120, 40, 4, 10);
        String code = captcha.getCode();
        String imageBase64 = captcha.getImageBase64();
        String key = IdUtil.fastSimpleUUID();

        Map<String, String> result = new HashMap<>();
        result.put("key", key);
        result.put("image", "data:image/png;base64," + imageBase64);
        result.put("code", code);

        return result;
    }

    @Override
    public String uploadAvatar(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BizException("上传文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        String suffix = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
        String filename = IdUtil.fastSimpleUUID() + suffix;

        File dest = new File(UPLOAD_DIR + filename);
        if (!dest.getParentFile().exists()) {
            dest.getParentFile().mkdirs();
        }

        try {
            file.transferTo(dest);
        } catch (IOException e) {
            log.error("上传文件失败", e);
            throw new BizException("上传文件失败");
        }

        return "/upload/" + filename;
    }

    @Override
    public void changePassword(String oldPassword, String newPassword) {
        User currentUser = getCurrentUser();

        boolean valid = false;
        try {
            valid = PasswordUtil.matches(oldPassword, currentUser.getPassword());
        } catch (Exception e) {
        }
        if (!valid) {
            String md5Old = cn.hutool.crypto.SecureUtil.md5(oldPassword);
            valid = md5Old.equals(currentUser.getPassword());
        }
        if (!valid) {
            throw new BizException("原密码错误");
        }

        currentUser.setPassword(PasswordUtil.encode(newPassword));
        updateById(currentUser);
    }
}
