package com.example.mall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mall.common.Result;
import com.example.mall.entity.ProductComment;
import com.example.mall.mapper.ProductCommentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/admin/review")
public class AdminReviewController {

    @Autowired
    private ProductCommentMapper commentMapper;

    @GetMapping("/list")
    public Result<Page<ProductComment>> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                             @RequestParam(defaultValue = "10") Integer pageSize,
                                             @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<ProductComment> wrapper = new LambdaQueryWrapper<ProductComment>()
                .orderByDesc(ProductComment::getCreateTime);
        if (status != null) {
            wrapper.eq(ProductComment::getStatus, status);
        }
        return Result.success(commentMapper.selectPage(new Page<>(pageNum, pageSize), wrapper));
    }

    @PutMapping("/{id}/reply")
    public Result<Void> reply(@PathVariable Long id, @RequestBody Map<String, String> body) {
        ProductComment comment = commentMapper.selectById(id);
        comment.setReply(body.get("reply"));
        comment.setReplyTime(LocalDateTime.now());
        commentMapper.updateById(comment);
        return Result.success();
    }
}
