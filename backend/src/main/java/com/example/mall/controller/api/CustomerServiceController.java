package com.example.mall.controller.api;

import com.example.mall.common.Result;
import com.example.mall.entity.CsConversation;
import com.example.mall.entity.CsMessage;
import com.example.mall.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/cs")
public class CustomerServiceController {

    @Autowired
    private CustomerService customerService;

    @GetMapping("/conversations")
    public Result<List<CsConversation>> conversations() {
        return Result.success(customerService.conversations());
    }

    @GetMapping("/messages/{conversationId}")
    public Result<List<CsMessage>> messages(@PathVariable Long conversationId) {
        return Result.success(customerService.messages(conversationId));
    }

    @PostMapping("/send")
    public Result<CsConversation> send(@RequestBody Map<String, Object> body) {
        return Result.success(customerService.send(body));
    }
}
