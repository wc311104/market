package com.example.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.mall.dto.LoginDTO;
import com.example.mall.dto.RegisterDTO;
import com.example.mall.entity.User;
import com.example.mall.vo.LoginVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface UserService extends IService<User> {

    LoginVO login(LoginDTO loginDTO);

    void register(RegisterDTO registerDTO);

    User getCurrentUser();

    void logout();

    void updateUserInfo(User user);

    Map<String, String> generateCaptcha();

    String uploadAvatar(MultipartFile file);

    void changePassword(String oldPassword, String newPassword);
}
