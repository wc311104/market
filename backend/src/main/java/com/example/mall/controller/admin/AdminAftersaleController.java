package com.example.mall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mall.common.Result;
import com.example.mall.entity.OrderAftersale;
import com.example.mall.mapper.OrderAftersaleMapper;
import com.example.mall.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin/aftersale")
public class AdminAftersaleController {

    @Autowired
    private OrderAftersaleMapper aftersaleMapper;

    @Autowired
    private OrderService orderService;

    @GetMapping("/list")
    public Result<Page<OrderAftersale>> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                             @RequestParam(defaultValue = "10") Integer pageSize,
                                             @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<OrderAftersale> wrapper = new LambdaQueryWrapper<OrderAftersale>()
                .orderByDesc(OrderAftersale::getCreateTime);
        if (status != null) {
            wrapper.eq(OrderAftersale::getAftersaleStatus, status);
        }
        return Result.success(aftersaleMapper.selectPage(new Page<>(pageNum, pageSize), wrapper));
    }

    @GetMapping("/{id}")
    public Result<OrderAftersale> detail(@PathVariable Long id) {
        return Result.success(aftersaleMapper.selectById(id));
    }

    @PutMapping("/{id}/handle")
    public Result<Void> handle(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Integer status = Integer.valueOf(String.valueOf(body.get("status")));
        String remark = body.get("remark") == null ? "" : String.valueOf(body.get("remark"));
        orderService.handleAftersale(id, status, remark);
        return Result.success();
    }
}
