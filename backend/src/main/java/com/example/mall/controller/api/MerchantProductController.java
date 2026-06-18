package com.example.mall.controller.api;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mall.common.BizException;
import com.example.mall.common.Result;
import com.example.mall.entity.Goods;
import com.example.mall.mapper.GoodsMapper;
import com.example.mall.utils.AuthContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/merchant/product")
public class MerchantProductController {

    @Autowired
    private GoodsMapper goodsMapper;

    @GetMapping("/list")
    public Result<Page<Goods>> list(@RequestParam(defaultValue = "1") Integer page,
                                    @RequestParam(required = false) Integer pageNum,
                                    @RequestParam(defaultValue = "10") Integer size,
                                    @RequestParam(required = false) Integer pageSize,
                                    @RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) Integer status) {
        AuthContext.requireRole("MERCHANT");
        int current = pageNum == null ? page : pageNum;
        int limit = pageSize == null ? size : pageSize;
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<Goods>()
                .eq(Goods::getMerchantId, AuthContext.getUserId())
                .orderByDesc(Goods::getCreateTime);
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like(Goods::getName, keyword);
        }
        if (status != null) {
            wrapper.eq(Goods::getStatus, status);
        }
        return Result.success(goodsMapper.selectPage(new Page<>(current, limit), wrapper));
    }

    @PostMapping
    public Result<Goods> add(@RequestBody Goods goods) {
        AuthContext.requireRole("MERCHANT");
        goods.setId(null);
        goods.setMerchantId(AuthContext.getUserId());
        goods.setStatus(0);
        goods.setReviewStatus(0);
        if (goods.getSales() == null) goods.setSales(0);
        goodsMapper.insert(goods);
        return Result.success(goods);
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Goods goods) {
        Goods existing = requireOwnGoods(id);
        goods.setId(id);
        goods.setMerchantId(existing.getMerchantId());
        goods.setReviewStatus(0);
        goods.setStatus(0);
        goodsMapper.updateById(goods);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody java.util.Map<String, Integer> body) {
        Goods existing = requireOwnGoods(id);
        Integer status = body.get("status");
        if (status == null) {
            throw new BizException("status is required");
        }
        if (status == 1 && (existing.getReviewStatus() == null || existing.getReviewStatus() != 1)) {
            throw new BizException("product must be approved before listing");
        }
        existing.setStatus(status);
        goodsMapper.updateById(existing);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        requireOwnGoods(id);
        goodsMapper.deleteById(id);
        return Result.success();
    }

    private Goods requireOwnGoods(Long id) {
        AuthContext.requireRole("MERCHANT");
        Goods goods = goodsMapper.selectById(id);
        if (goods == null || goods.getMerchantId() == null || !goods.getMerchantId().equals(AuthContext.getUserId())) {
            throw new BizException("product not found");
        }
        return goods;
    }
}
