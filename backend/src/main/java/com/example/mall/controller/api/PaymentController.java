package com.example.mall.controller.api;

import com.example.mall.common.Result;
import com.example.mall.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/payment")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @GetMapping("/status")
    public Result<Map<String, Object>> status() {
        return Result.success(paymentService.status());
    }

    @GetMapping("/info/{orderId}")
    public Result<Map<String, Object>> info(@PathVariable Long orderId) {
        return Result.success(paymentService.info(orderId));
    }

    @PostMapping("/pay/{orderId}")
    public Result<Map<String, Object>> pay(@PathVariable Long orderId,
                                           @RequestBody(required = false) Map<String, String> body) {
        String method = body == null ? "mock" : body.getOrDefault("method", "mock");
        return Result.success(paymentService.mockPay(orderId, method));
    }

    @PostMapping("/alipay/{orderId}")
    public Result<Map<String, Object>> alipay(@PathVariable Long orderId) {
        return Result.success(paymentService.createAlipay(orderId));
    }

    @PostMapping("/notify")
    public String notify(@RequestParam Map<String, String> params) {
        String orderNo = params.get("out_trade_no");
        String tradeNo = params.getOrDefault("trade_no", "");
        paymentService.notifyPaid(orderNo, tradeNo, params.toString());
        return "success";
    }

    @GetMapping("/query/{orderId}")
    public Result<Map<String, Object>> query(@PathVariable Long orderId) {
        return Result.success(paymentService.query(orderId));
    }
}
