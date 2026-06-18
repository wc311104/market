package com.example.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.mall.dto.CommentDTO;
import com.example.mall.entity.ProductComment;

public interface CommentService extends IService<ProductComment> {

    void addComment(Long userId, CommentDTO commentDTO);

    Page<ProductComment> getCommentPage(Long productId, Integer pageNum, Integer pageSize);
}
