package com.example.mall.controller.api;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.mall.common.BizException;
import com.example.mall.common.Result;
import com.example.mall.entity.Goods;
import com.example.mall.entity.OrderAftersale;
import com.example.mall.mapper.GoodsMapper;
import com.example.mall.mapper.OrderAftersaleMapper;
import com.example.mall.service.OrderService;
import com.example.mall.utils.AuthContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/merchant/aftersale")
public class MerchantAfterSaleController {

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private OrderAftersaleMapper aftersaleMapper;

    @Autowired
    private OrderService orderService;

    @GetMapping("/list")
    public Result<List<OrderAftersale>> list(@RequestParam(required = false) Integer status) {
        AuthContext.requireRole("MERCHANT");
        List<Long> goodsIds = goodsMapper.selectList(new LambdaQueryWrapper<Goods>().eq(Goods::getMerchantId, AuthContext.getUserId()))
                .stream().map(Goods::getId).collect(Collectors.toList());
        if (goodsIds.isEmpty()) {
            return Result.success(java.util.Collections.emptyList());
        }
        LambdaQueryWrapper<OrderAftersale> wrapper = new LambdaQueryWrapper<OrderAftersale>()
                .in(OrderAftersale::getGoodsId, goodsIds)
                .orderByDesc(OrderAftersale::getCreateTime);
        if (status != null) {
            wrapper.eq(OrderAftersale::getAftersaleStatus, status);
        }
        return Result.success(aftersaleMapper.selectList(wrapper));
    }

    @GetMapping("/{id}")
    public Result<OrderAftersale> detail(@PathVariable Long id) {
        return Result.success(requireOwnAfterSale(id));
    }

    @PutMapping("/{id}/handle")
    public Result<Void> handle(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        requireOwnAfterSale(id);
        Integer status = Integer.valueOf(String.valueOf(body.get("status")));
        String remark = body.get("remark") == null ? "" : String.valueOf(body.get("remark"));
        if (status == 2 && remark.trim().isEmpty()) {
            throw new BizException("reject reason is required");
        }
        orderService.handleAftersale(id, status, remark);
        return Result.success();
    }

    private OrderAftersale requireOwnAfterSale(Long id) {
        AuthContext.requireRole("MERCHANT");
        OrderAftersale aftersale = aftersaleMapper.selectById(id);
        if (aftersale == null) {
            throw new BizException("aftersale not found");
        }
        Goods goods = goodsMapper.selectById(aftersale.getGoodsId());
        if (goods == null || goods.getMerchantId() == null || !goods.getMerchantId().equals(AuthContext.getUserId())) {
            throw new BizException("aftersale not found");
        }
        return aftersale;
    }
}
