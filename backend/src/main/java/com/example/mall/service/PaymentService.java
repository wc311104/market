package com.example.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.mall.common.BizException;
import com.example.mall.common.ResultCode;
import com.example.mall.entity.Orders;
import com.example.mall.entity.PaymentRecord;
import com.example.mall.mapper.OrderMapper;
import com.example.mall.mapper.PaymentRecordMapper;
import com.example.mall.mapper.UserCouponMapper;
import com.example.mall.entity.UserCoupon;
import com.example.mall.utils.AuthContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class PaymentService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private PaymentRecordMapper paymentRecordMapper;

    @Autowired
    private UserCouponMapper userCouponMapper;

    @Value("${alipay.app-id:}")
    private String alipayAppId;

    @Value("${alipay.gateway:https://openapi-sandbox.dl.alipaydev.com/gateway.do}")
    private String alipayGateway;

    @Value("${alipay.notify-url:}")
    private String notifyUrl;

    @Value("${alipay.return-url:http://localhost:3000/order}")
    private String returnUrl;

    public boolean isAlipayConfigured() {
        return alipayAppId != null && !alipayAppId.trim().isEmpty() && !alipayAppId.contains("your-");
    }

    public Map<String, Object> status() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("configured", isAlipayConfigured());
        data.put("gateway", alipayGateway);
        data.put("notifyUrl", notifyUrl);
        data.put("mode", isAlipayConfigured() ? "sandbox" : "mock");
        return data;
    }

    public Map<String, Object> info(Long orderId) {
        Orders order = requireOwnedOrder(orderId);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("orderId", order.getId());
        data.put("orderNo", order.getOrderNo());
        data.put("payAmount", order.getPayAmount());
        data.put("totalAmount", order.getTotalAmount());
        data.put("discountAmount", order.getDiscountAmount());
        data.put("status", order.getOrderStatus());
        data.put("payTime", order.getPayTime());
        data.put("configured", isAlipayConfigured());
        return data;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> mockPay(Long orderId, String method) {
        Orders order = requireOwnOrder(orderId);
        markOrderPaid(order, method == null ? "mock" : method, "MOCK" + System.currentTimeMillis(), null);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("success", true);
        data.put("orderId", order.getId());
        data.put("orderNo", order.getOrderNo());
        data.put("status", 1);
        data.put("message", "mock payment success");
        return data;
    }

    public Map<String, Object> createAlipay(Long orderId) {
        Orders order = requireOwnOrder(orderId);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("configured", isAlipayConfigured());
        data.put("orderId", order.getId());
        data.put("orderNo", order.getOrderNo());
        data.put("amount", order.getPayAmount());
        if (isAlipayConfigured()) {
            String payUrl = alipayGateway + "?charset=utf-8&method=alipay.trade.page.pay&out_trade_no="
                    + order.getOrderNo() + "&total_amount=" + order.getPayAmount()
                    + "&return_url=" + returnUrl;
            data.put("payUrl", payUrl);
            data.put("html", "<form method=\"post\" action=\"" + alipayGateway + "\"></form>");
        } else {
            data.put("payUrl", "/payment/" + order.getId() + "?mock=1");
            data.put("html", "<html><body><h1>Mock payment</h1></body></html>");
        }
        return data;
    }

    @Transactional(rollbackFor = Exception.class)
    public void notifyPaid(String orderNo, String tradeNo, String payload) {
        Orders order = orderMapper.selectOne(new LambdaQueryWrapper<Orders>().eq(Orders::getOrderNo, orderNo));
        if (order == null) {
            throw new BizException(ResultCode.ORDER_NOT_EXIST);
        }
        markOrderPaid(order, "alipay", tradeNo, payload);
    }

    public Map<String, Object> query(Long orderId) {
        Orders order = requireOwnedOrder(orderId);
        PaymentRecord record = paymentRecordMapper.selectOne(new LambdaQueryWrapper<PaymentRecord>()
                .eq(PaymentRecord::getOrderId, orderId)
                .orderByDesc(PaymentRecord::getCreateTime)
                .last("LIMIT 1"));
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("orderStatus", order.getOrderStatus());
        data.put("paid", order.getOrderStatus() != null && order.getOrderStatus() > 0 && order.getOrderStatus() != 4);
        data.put("payment", record);
        return data;
    }

    private Orders requireOwnOrder(Long orderId) {
        Orders order = requireOwnedOrder(orderId);
        if (order.getOrderStatus() == null || order.getOrderStatus() != 0) {
            throw new BizException("order is not waiting for payment");
        }
        return order;
    }

    private Orders requireOwnedOrder(Long orderId) {
        Orders order = orderMapper.selectById(orderId);
        Long userId = AuthContext.getUserId();
        if (order == null || !userId.equals(order.getUserId())) {
            throw new BizException(ResultCode.ORDER_NOT_EXIST);
        }
        return order;
    }

    private void markOrderPaid(Orders order, String method, String tradeNo, String payload) {
        if (order.getOrderStatus() != null && order.getOrderStatus() != 0) {
            return;
        }
        order.setOrderStatus(1);
        order.setPayType("alipay".equalsIgnoreCase(method) ? 1 : 0);
        order.setPayTime(LocalDateTime.now());
        orderMapper.updateById(order);

        if (order.getCouponId() != null) {
            UserCoupon userCoupon = userCouponMapper.selectById(order.getCouponId());
            if (userCoupon != null && userCoupon.getStatus() != null && userCoupon.getStatus() == 0) {
                userCoupon.setStatus(1);
                userCoupon.setUsedTime(LocalDateTime.now());
                userCoupon.setOrderId(order.getId());
                userCouponMapper.updateById(userCoupon);
            }
        }

        PaymentRecord record = new PaymentRecord();
        record.setOrderId(order.getId());
        record.setOrderNo(order.getOrderNo());
        record.setPayMethod(method);
        record.setTradeNo(tradeNo);
        record.setAmount(order.getPayAmount());
        record.setStatus(1);
        record.setCallbackPayload(payload);
        paymentRecordMapper.insert(record);
    }
}
