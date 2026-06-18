package com.example.mall.controller.api;

import com.example.mall.common.Result;
import com.example.mall.dto.CartAddDTO;
import com.example.mall.dto.CartUpdateDTO;
import com.example.mall.entity.User;
import com.example.mall.service.CartService;
import com.example.mall.service.UserService;
import com.example.mall.vo.CartVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Api(tags = "前台-购物车接口")
@RestController
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private UserService userService;

    @ApiOperation("获取购物车列表")
    @GetMapping("/list")
    public Result<List<CartVO>> getCartList() {
        User user = userService.getCurrentUser();
        List<CartVO> cartList = cartService.getCartList(user.getId());
        return Result.success(cartList);
    }

    @ApiOperation("添加商品到购物车")
    @PostMapping("/add")
    public Result<Void> addToCart(@Validated @RequestBody CartAddDTO cartAddDTO) {
        User user = userService.getCurrentUser();
        cartService.addToCart(user.getId(), cartAddDTO);
        return Result.success();
    }

    @ApiOperation("更新购物车")
    @PutMapping("/update")
    public Result<Void> updateCart(@Validated @RequestBody CartUpdateDTO cartUpdateDTO) {
        User user = userService.getCurrentUser();
        cartService.updateCart(user.getId(), cartUpdateDTO);
        return Result.success();
    }

    @ApiOperation("删除购物车商品")
    @DeleteMapping("/delete")
    public Result<Void> deleteCart(@RequestBody Map<String, List<Long>> params) {
        User user = userService.getCurrentUser();
        List<Long> ids = params.get("ids");
        cartService.deleteCart(user.getId(), ids);
        return Result.success();
    }

    @ApiOperation("选择购物车商品")
    @PutMapping("/select")
    public Result<Void> selectCart(@RequestBody Map<String, Object> params) {
        User user = userService.getCurrentUser();
        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) params.get("ids");
        Integer selected = (Integer) params.get("selected");
        cartService.selectCart(user.getId(), ids, selected);
        return Result.success();
    }

    @ApiOperation("全选/取消全选")
    @PutMapping("/select-all")
    public Result<Void> selectAllCart(@RequestBody Map<String, Integer> params) {
        User user = userService.getCurrentUser();
        Integer selected = params.get("selected");
        List<CartVO> cartList = cartService.getCartList(user.getId());
        List<Long> ids = cartList.stream().map(CartVO::getId).collect(Collectors.toList());
        cartService.selectCart(user.getId(), ids, selected);
        return Result.success();
    }
}
