package com.example.mall.controller.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mall.common.Result;
import com.example.mall.dto.CommentDTO;
import com.example.mall.entity.ProductComment;
import com.example.mall.service.CommentService;
import com.example.mall.service.UserService;
import com.example.mall.vo.PageVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Api(tags = "前台-评价接口")
@RestController
@RequestMapping("/review")
public class ReviewController {

    @Autowired
    private CommentService commentService;

    @Autowired
    private UserService userService;

    @ApiOperation("评价列表")
    @GetMapping("/list")
    public Result<PageVO<ProductComment>> getReviewList(
            @ApiParam(value = "商品ID") @RequestParam(required = false) Long productId,
            @ApiParam(value = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam(value = "每页数量", example = "10") @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<ProductComment> page;
        if (productId != null) {
            page = commentService.getCommentPage(productId, pageNum, pageSize);
        } else {
            page = commentService.getCommentPage(0L, pageNum, pageSize);
        }

        PageVO<ProductComment> pageVO = new PageVO<>();
        pageVO.setPageNum((int) page.getCurrent());
        pageVO.setPageSize((int) page.getSize());
        pageVO.setTotal(page.getTotal());
        pageVO.setPages((int) page.getPages());
        pageVO.setList(page.getRecords());

        return Result.success(pageVO);
    }

    @ApiOperation("添加评价")
    @PostMapping("/add")
    public Result<Void> addReview(@Validated @RequestBody CommentDTO commentDTO) {
        Long userId = userService.getCurrentUser().getId();
        commentService.addComment(userId, commentDTO);
        return Result.success();
    }

    @ApiOperation("更新评价")
    @PutMapping("/update/{id}")
    public Result<Void> updateReview(
            @ApiParam(value = "评价ID", required = true) @PathVariable Long id,
            @RequestBody CommentDTO commentDTO) {
        Long userId = userService.getCurrentUser().getId();
        ProductComment comment = commentService.getById(id);
        if (comment != null && comment.getUserId().equals(userId)) {
            comment.setContent(commentDTO.getContent());
            comment.setRating(commentDTO.getRating());
            commentService.updateById(comment);
        }
        return Result.success();
    }

    @ApiOperation("删除评价")
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteReview(@ApiParam(value = "评价ID", required = true) @PathVariable Long id) {
        Long userId = userService.getCurrentUser().getId();
        ProductComment comment = commentService.getById(id);
        if (comment != null && comment.getUserId().equals(userId)) {
            commentService.removeById(id);
        }
        return Result.success();
    }

    @ApiOperation("我的评价")
    @GetMapping("/my")
    public Result<PageVO<ProductComment>> getMyReviews(
            @ApiParam(value = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam(value = "每页数量", example = "10") @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = userService.getCurrentUser().getId();
        Page<ProductComment> page = commentService.page(
                new Page<>(pageNum, pageSize),
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ProductComment>()
                        .eq(ProductComment::getUserId, userId)
                        .orderByDesc(ProductComment::getCreateTime)
        );

        PageVO<ProductComment> pageVO = new PageVO<>();
        pageVO.setPageNum((int) page.getCurrent());
        pageVO.setPageSize((int) page.getSize());
        pageVO.setTotal(page.getTotal());
        pageVO.setPages((int) page.getPages());
        pageVO.setList(page.getRecords());

        return Result.success(pageVO);
    }
}
