package com.example.mall.controller.api;

import com.example.mall.common.Result;
import com.example.mall.service.MerchantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/merchant")
public class MerchantController {

    @Autowired
    private MerchantService merchantService;

    @PostMapping("/register")
    public Result<Map<String, Object>> register(@RequestBody Map<String, String> body) {
        return Result.success(merchantService.register(body));
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        return Result.success(merchantService.login(body));
    }

    @GetMapping("/info")
    public Result<Map<String, Object>> info() {
        return Result.success(merchantService.info());
    }

    @PutMapping("/info")
    public Result<Map<String, Object>> updateInfo(@RequestBody Map<String, String> body) {
        return Result.success(merchantService.updateInfo(body));
    }
}
