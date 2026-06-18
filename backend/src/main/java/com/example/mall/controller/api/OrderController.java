package com.example.mall.controller.api;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mall.common.Result;
import com.example.mall.dto.AftersaleDTO;
import com.example.mall.dto.OrderCreateDTO;
import com.example.mall.dto.OrderQueryDTO;
import com.example.mall.entity.OrderAftersale;
import com.example.mall.mapper.OrderAftersaleMapper;
import com.example.mall.service.OrderService;
import com.example.mall.service.UserService;
import com.example.mall.vo.OrderListVO;
import com.example.mall.vo.OrderVO;
import com.example.mall.vo.PageVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.function.Supplier;

@Api(tags = "前台-订单接口")
@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @Autowired
    private OrderAftersaleMapper orderAftersaleMapper;

    @ApiOperation("创建订单")
    @PostMapping("/create")
    public Result<String> createOrder(@Validated @RequestBody OrderCreateDTO orderCreateDTO) {
        String orderNo = orderService.createOrder(orderCreateDTO);
        return Result.success(orderNo);
    }

    @ApiOperation("订单列表")
    @GetMapping("/list")
    public Result<Page<OrderListVO>> getOrderList(@ModelAttribute OrderQueryDTO orderQueryDTO) {
        Page<OrderListVO> page = orderService.getOrderList(orderQueryDTO);
        return Result.success(page);
    }

    @ApiOperation("订单详情")
    @GetMapping("/detail/{id}")
    public Result<OrderVO> getOrderDetail(@ApiParam(value = "订单ID", required = true) @PathVariable Long id) {
        OrderVO orderVO = orderService.getOrderDetail(id);
        return Result.success(orderVO);
    }

    @ApiOperation("取消订单")
    @PostMapping("/cancel/{id}")
    public Result<Void> cancelOrder(
            @ApiParam(value = "订单ID", required = true) @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> params) {
        String cancelReason = params != null ? params.get("cancelReason") : "用户取消订单";
        orderService.cancelOrder(id, cancelReason);
        return Result.success();
    }

    @ApiOperation("支付成功回调（支付宝沙箱模拟）")
    @PostMapping("/pay/success/{id}")
    public Result<String> paySuccess(@ApiParam(value = "订单ID", required = true) @PathVariable Long id) {
        String result = orderService.paySuccess(id);
        return Result.success(result);
    }

    @ApiOperation("确认收货")
    @PostMapping("/confirm/{id}")
    public Result<Void> confirmReceive(@ApiParam(value = "订单ID", required = true) @PathVariable Long id) {
        orderService.confirmReceive(id);
        return Result.success();
    }

    @ApiOperation("申请售后")
    @PostMapping("/aftersale/apply")
    public Result<Long> applyAftersale(@Validated @RequestBody AftersaleDTO aftersaleDTO) {
        Long aftersaleId = orderService.applyAftersale(aftersaleDTO);
        return Result.success(aftersaleId);
    }

    @ApiOperation("售后列表")
    @GetMapping("/aftersale/list")
    public Result<PageVO<OrderAftersale>> getAfterSaleList(
            @ApiParam(value = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam(value = "每页数量", example = "10") @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = userService.getCurrentUser().getId();
        Page<OrderAftersale> page = orderAftersaleMapper.selectPage(
                new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<OrderAftersale>()
                        .eq(OrderAftersale::getUserId, userId)
                        .orderByDesc(OrderAftersale::getCreateTime)
        );

        PageVO<OrderAftersale> pageVO = new PageVO<>();
        pageVO.setPageNum((int) page.getCurrent());
        pageVO.setPageSize((int) page.getSize());
        pageVO.setTotal(page.getTotal());
        pageVO.setPages((int) page.getPages());
        pageVO.setList(page.getRecords());

        return Result.success(pageVO);
    }

    @ApiOperation("取消售后")
    @PostMapping("/aftersale/cancel/{id}")
    public Result<Void> cancelAfterSale(@ApiParam(value = "售后ID", required = true) @PathVariable Long id) {
        Long userId = userService.getCurrentUser().getId();
        OrderAftersale aftersale = orderAftersaleMapper.selectById(id);
        if (aftersale != null && aftersale.getUserId().equals(userId) && aftersale.getAftersaleStatus() == 0) {
            aftersale.setAftersaleStatus(4);
            orderAftersaleMapper.updateById(aftersale);
        }
        return Result.success();
    }
}
