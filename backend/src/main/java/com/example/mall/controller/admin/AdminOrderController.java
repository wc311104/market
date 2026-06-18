package com.example.mall.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mall.common.Result;
import com.example.mall.dto.OrderQueryDTO;
import com.example.mall.service.OrderService;
import com.example.mall.vo.OrderListVO;
import com.example.mall.vo.OrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Api(tags = "后台-订单管理")
@RestController
@RequestMapping("/admin/order")
public class AdminOrderController {

    @Autowired
    private OrderService orderService;

    @ApiOperation("订单列表")
    @GetMapping("/list")
    public Result<Page<OrderListVO>> getOrderList(@ModelAttribute OrderQueryDTO orderQueryDTO) {
        Page<OrderListVO> page = orderService.getAdminOrderList(orderQueryDTO);
        return Result.success(page);
    }

    @ApiOperation("订单详情")
    @GetMapping("/detail/{id}")
    public Result<OrderVO> getOrderDetail(@ApiParam(value = "订单ID", required = true) @PathVariable Long id) {
        OrderVO orderVO = orderService.getOrderDetail(id);
        return Result.success(orderVO);
    }

    @ApiOperation("修改订单状态")
    @PutMapping("/status/{id}")
    public Result<Void> updateOrderStatus(
            @ApiParam(value = "订单ID", required = true) @PathVariable Long id,
            @ApiParam(value = "订单状态: 0-待支付, 1-待发货, 2-待收货, 3-已完成, 4-已取消", required = true) @RequestParam Integer status) {
        orderService.updateOrderStatus(id, status);
        return Result.success();
    }

    @ApiOperation("发货")
    @PostMapping("/delivery/{id}")
    public Result<Void> delivery(
            @ApiParam(value = "订单ID", required = true) @PathVariable Long id,
            @RequestBody Map<String, String> params) {
        String logisticsCompany = params != null ? params.get("logisticsCompany") : "";
        String trackingNo = params != null ? params.get("trackingNo") : "";
        orderService.delivery(id, logisticsCompany, trackingNo);
        return Result.success();
    }

    @ApiOperation("售后处理")
    @PutMapping("/aftersale/handle/{id}")
    public Result<Void> handleAftersale(
            @ApiParam(value = "售后ID", required = true) @PathVariable Long id,
            @ApiParam(value = "处理状态: 1-同意, 2-拒绝", required = true) @RequestParam Integer status,
            @RequestBody(required = false) Map<String, String> params) {
        String handleRemark = params != null ? params.get("handleRemark") : "";
        orderService.handleAftersale(id, status, handleRemark);
        return Result.success();
    }
}
