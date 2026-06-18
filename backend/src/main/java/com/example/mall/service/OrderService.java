package com.example.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.mall.dto.AftersaleDTO;
import com.example.mall.dto.OrderCreateDTO;
import com.example.mall.dto.OrderQueryDTO;
import com.example.mall.entity.Orders;
import com.example.mall.vo.OrderListVO;
import com.example.mall.vo.OrderVO;

public interface OrderService extends IService<Orders> {

    String createOrder(OrderCreateDTO orderCreateDTO);

    Page<OrderListVO> getOrderList(OrderQueryDTO orderQueryDTO);

    OrderVO getOrderDetail(Long orderId);

    void cancelOrder(Long orderId, String cancelReason);

    void timeoutCancel(Long orderId);

    String paySuccess(Long orderId);

    void confirmReceive(Long orderId);

    Long applyAftersale(AftersaleDTO aftersaleDTO);

    Page<OrderListVO> getAdminOrderList(OrderQueryDTO orderQueryDTO);

    void updateOrderStatus(Long orderId, Integer orderStatus);

    void delivery(Long orderId, String logisticsCompany, String trackingNo);

    void handleAftersale(Long aftersaleId, Integer status, String handleRemark);
}
