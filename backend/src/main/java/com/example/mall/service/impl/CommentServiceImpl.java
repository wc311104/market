package com.example.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mall.common.BizException;
import com.example.mall.common.ResultCode;
import com.example.mall.dto.CommentDTO;
import com.example.mall.entity.Product;
import com.example.mall.entity.ProductComment;
import com.example.mall.entity.User;
import com.example.mall.mapper.ProductCommentMapper;
import com.example.mall.service.CommentService;
import com.example.mall.service.ProductService;
import com.example.mall.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class CommentServiceImpl extends ServiceImpl<ProductCommentMapper, ProductComment> implements CommentService {

    @Autowired
    private ProductService productService;

    @Autowired
    private UserService userService;

    @Override
    public void addComment(Long userId, CommentDTO commentDTO) {
        if (userId == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }
        Product product = productService.getById(commentDTO.getProductId());
        if (product == null) {
            throw new BizException("商品不存在");
        }

        User user = userService.getById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }

        ProductComment comment = new ProductComment();
        comment.setProductId(commentDTO.getProductId());
        comment.setOrderId(commentDTO.getOrderId());
        comment.setUserId(userId);
        comment.setNickname(user.getNickname());
        comment.setAvatar(user.getAvatar());
        comment.setRating(commentDTO.getRating());
        comment.setContent(commentDTO.getContent());
        comment.setImages(commentDTO.getImages());
        comment.setIsAnonymous(commentDTO.getIsAnonymous() != null ? commentDTO.getIsAnonymous() : 0);
        comment.setIsTop(0);
        comment.setStatus(0);

        if (comment.getIsAnonymous() == 1) {
            comment.setNickname("匿名用户");
            comment.setAvatar(null);
        }

        this.save(comment);
    }

    @Override
    public Page<ProductComment> getCommentPage(Long productId, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<ProductComment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductComment::getProductId, productId);
        wrapper.eq(ProductComment::getStatus, 1);
        wrapper.orderByDesc(ProductComment::getIsTop, ProductComment::getCreateTime);

        return this.page(new Page<>(pageNum, pageSize), wrapper);
    }
}
