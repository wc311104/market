package com.example.mall.controller.api;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.mall.common.BizException;
import com.example.mall.common.Result;
import com.example.mall.entity.Goods;
import com.example.mall.entity.ProductComment;
import com.example.mall.mapper.GoodsMapper;
import com.example.mall.mapper.ProductCommentMapper;
import com.example.mall.utils.AuthContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/merchant/review")
public class MerchantReviewController {

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private ProductCommentMapper commentMapper;

    @GetMapping("/list")
    public Result<List<ProductComment>> list() {
        AuthContext.requireRole("MERCHANT");
        List<Long> goodsIds = goodsMapper.selectList(new LambdaQueryWrapper<Goods>().eq(Goods::getMerchantId, AuthContext.getUserId()))
                .stream().map(Goods::getId).collect(Collectors.toList());
        if (goodsIds.isEmpty()) {
            return Result.success(Collections.emptyList());
        }
        return Result.success(commentMapper.selectList(new LambdaQueryWrapper<ProductComment>()
                .in(ProductComment::getProductId, goodsIds)
                .orderByDesc(ProductComment::getCreateTime)));
    }

    @PutMapping("/{id}/reply")
    public Result<Void> reply(@PathVariable Long id, @RequestBody Map<String, String> body) {
        ProductComment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BizException("review not found");
        }
        Goods goods = goodsMapper.selectById(comment.getProductId());
        if (goods == null || goods.getMerchantId() == null || !goods.getMerchantId().equals(AuthContext.getUserId())) {
            throw new BizException("review not found");
        }
        comment.setReply(body.get("reply"));
        comment.setReplyTime(LocalDateTime.now());
        commentMapper.updateById(comment);
        return Result.success();
    }
}
