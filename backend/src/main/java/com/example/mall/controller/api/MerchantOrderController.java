package com.example.mall.controller.api;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mall.common.BizException;
import com.example.mall.common.Result;
import com.example.mall.entity.Goods;
import com.example.mall.entity.OrderItem;
import com.example.mall.entity.Orders;
import com.example.mall.mapper.GoodsMapper;
import com.example.mall.mapper.OrderItemMapper;
import com.example.mall.mapper.OrderMapper;
import com.example.mall.utils.AuthContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/merchant/order")
public class MerchantOrderController {

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private OrderMapper orderMapper;

    @GetMapping("/list")
    public Result<Page<Orders>> list(@RequestParam(defaultValue = "1") Integer page,
                                     @RequestParam(required = false) Integer pageNum,
                                     @RequestParam(defaultValue = "10") Integer size,
                                     @RequestParam(required = false) Integer pageSize,
                                     @RequestParam(required = false) Integer status) {
        AuthContext.requireRole("MERCHANT");
        Set<Long> orderIds = merchantOrderIds();
        if (orderIds.isEmpty()) {
            return Result.success(new Page<>(pageNum == null ? page : pageNum, pageSize == null ? size : pageSize));
        }
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<Orders>()
                .in(Orders::getId, orderIds)
                .orderByDesc(Orders::getCreateTime);
        if (status != null) {
            wrapper.eq(Orders::getOrderStatus, status);
        }
        return Result.success(orderMapper.selectPage(new Page<>(pageNum == null ? page : pageNum, pageSize == null ? size : pageSize), wrapper));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        requireMerchantOrder(id);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("order", orderMapper.selectById(id));
        data.put("items", orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, id)));
        return Result.success(data);
    }

    @PutMapping("/{id}/ship")
    public Result<Void> ship(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        Orders order = requireMerchantOrder(id);
        if (order.getOrderStatus() == null || order.getOrderStatus() != 1) {
            throw new BizException("order is not waiting shipment");
        }
        order.setOrderStatus(2);
        order.setDeliveryTime(LocalDateTime.now());
        if (body != null) {
            order.setTrackingNo(body.get("trackingNo"));
            order.setLogisticsNo(body.get("trackingNo"));
            order.setLogisticsCompany(body.get("logisticsCompany"));
        }
        orderMapper.updateById(order);
        return Result.success();
    }

    @PutMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id) {
        Orders order = requireMerchantOrder(id);
        if (order.getOrderStatus() == null || order.getOrderStatus() != 2) {
            throw new BizException("order is not waiting receive");
        }
        order.setOrderStatus(3);
        order.setReceiveTime(LocalDateTime.now());
        orderMapper.updateById(order);
        return Result.success();
    }

    private Orders requireMerchantOrder(Long orderId) {
        AuthContext.requireRole("MERCHANT");
        if (!merchantOrderIds().contains(orderId)) {
            throw new BizException("order not found");
        }
        Orders order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("order not found");
        }
        return order;
    }

    private Set<Long> merchantOrderIds() {
        List<Goods> goods = goodsMapper.selectList(new LambdaQueryWrapper<Goods>().eq(Goods::getMerchantId, AuthContext.getUserId()));
        List<Long> goodsIds = goods.stream().map(Goods::getId).collect(Collectors.toList());
        if (goodsIds.isEmpty()) {
            return Collections.emptySet();
        }
        return orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>().in(OrderItem::getGoodsId, goodsIds))
                .stream().map(OrderItem::getOrderId).collect(Collectors.toSet());
    }
}
