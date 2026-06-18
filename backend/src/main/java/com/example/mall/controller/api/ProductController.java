package com.example.mall.controller.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mall.common.Result;
import com.example.mall.dto.CartAddDTO;
import com.example.mall.dto.CartUpdateDTO;
import com.example.mall.dto.CommentDTO;
import com.example.mall.dto.ProductQueryDTO;
import com.example.mall.entity.ProductComment;
import com.example.mall.entity.ProductFavorite;
import com.example.mall.service.*;
import com.example.mall.vo.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Api(tags = "前台-商品接口")
@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private CartService cartService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private FavoriteService favoriteService;

    private Long getCurrentUserId() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return null;
        }
        HttpServletRequest request = attributes.getRequest();
        return (Long) request.getAttribute("userId");
    }

    @ApiOperation("商品列表（分页、分类、搜索）")
    @GetMapping("/list")
    public Result<PageVO<ProductListVO>> list(ProductQueryDTO queryDTO) {
        Page<ProductListVO> page = productService.getProductPage(queryDTO);

        PageVO<ProductListVO> pageVO = new PageVO<>();
        pageVO.setPageNum((int) page.getCurrent());
        pageVO.setPageSize((int) page.getSize());
        pageVO.setTotal(page.getTotal());
        pageVO.setPages((int) page.getPages());
        pageVO.setList(page.getRecords());

        return Result.success(pageVO);
    }

    @ApiOperation("商品详情")
    @GetMapping("/{id}")
    public Result<ProductVO> detail(@ApiParam(value = "商品ID", required = true) @PathVariable Long id) {
        ProductVO productVO = productService.getProductDetail(id);
        return Result.success(productVO);
    }

    @ApiOperation("商品分类树")
    @GetMapping("/category/tree")
    public Result<List<CategoryVO>> getCategoryTree() {
        List<CategoryVO> categoryTree = categoryService.getCategoryTree();
        return Result.success(categoryTree);
    }

    @ApiOperation("获取子分类")
    @GetMapping("/category/children/{parentId}")
    public Result<List<CategoryVO>> getCategoryChildren(@ApiParam(value = "父级分类ID", required = true) @PathVariable Long parentId) {
        List<CategoryVO> categoryList = categoryService.getCategoryByParent(parentId);
        return Result.success(categoryList);
    }

    @ApiOperation("商品评价列表")
    @GetMapping("/{id}/comments")
    public Result<PageVO<ProductComment>> getComments(
            @ApiParam(value = "商品ID", required = true) @PathVariable Long id,
            @ApiParam(value = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam(value = "每页数量", example = "10") @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<ProductComment> page = commentService.getCommentPage(id, pageNum, pageSize);

        PageVO<ProductComment> pageVO = new PageVO<>();
        pageVO.setPageNum((int) page.getCurrent());
        pageVO.setPageSize((int) page.getSize());
        pageVO.setTotal(page.getTotal());
        pageVO.setPages((int) page.getPages());
        pageVO.setList(page.getRecords());

        return Result.success(pageVO);
    }

    @ApiOperation("添加/取消收藏")
    @PostMapping("/favorite/{productId}")
    public Result<Void> toggleFavorite(@ApiParam(value = "商品ID", required = true) @PathVariable Long productId) {
        Long userId = getCurrentUserId();
        favoriteService.toggleFavorite(userId, productId);
        return Result.success();
    }

    @ApiOperation("收藏列表")
    @GetMapping("/favorite/list")
    public Result<PageVO<FavoriteVO>> getFavoriteList(
            @ApiParam(value = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam(value = "每页数量", example = "10") @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = getCurrentUserId();
        Page<FavoriteVO> page = favoriteService.getFavoritePage(userId, pageNum, pageSize);

        PageVO<FavoriteVO> pageVO = new PageVO<>();
        pageVO.setPageNum((int) page.getCurrent());
        pageVO.setPageSize((int) page.getSize());
        pageVO.setTotal(page.getTotal());
        pageVO.setPages((int) page.getPages());
        pageVO.setList(page.getRecords());

        return Result.success(pageVO);
    }

    @ApiOperation("检查是否已收藏")
    @GetMapping("/favorite/{productId}/check")
    public Result<Boolean> checkFavorite(@ApiParam(value = "商品ID", required = true) @PathVariable Long productId) {
        Long userId = getCurrentUserId();
        boolean isFavorite = favoriteService.isFavorite(userId, productId);
        return Result.success(isFavorite);
    }

    @ApiOperation("添加评价")
    @PostMapping("/comment")
    public Result<Void> addComment(@Validated @RequestBody CommentDTO commentDTO) {
        Long userId = getCurrentUserId();
        commentService.addComment(userId, commentDTO);
        return Result.success();
    }

    @ApiOperation("购物车列表")
    @GetMapping("/cart/list")
    public Result<List<CartVO>> getCartList() {
        Long userId = getCurrentUserId();
        List<CartVO> cartList = cartService.getCartList(userId);
        return Result.success(cartList);
    }

    @ApiOperation("添加购物车")
    @PostMapping("/cart/add")
    public Result<Void> addToCart(@Validated @RequestBody CartAddDTO cartAddDTO) {
        Long userId = getCurrentUserId();
        cartService.addToCart(userId, cartAddDTO);
        return Result.success();
    }

    @ApiOperation("更新购物车")
    @PutMapping("/cart/update")
    public Result<Void> updateCart(@Validated @RequestBody CartUpdateDTO cartUpdateDTO) {
        Long userId = getCurrentUserId();
        cartService.updateCart(userId, cartUpdateDTO);
        return Result.success();
    }

    @ApiOperation("删除购物车商品")
    @DeleteMapping("/cart/delete")
    public Result<Void> deleteCart(@ApiParam(value = "购物车ID列表", required = true) @RequestParam List<Long> ids) {
        Long userId = getCurrentUserId();
        cartService.deleteCart(userId, ids);
        return Result.success();
    }

    @ApiOperation("购物车全选/取消全选")
    @PutMapping("/cart/select/all")
    public Result<Void> selectAllCart(@ApiParam(value = "是否选中：0-未选中，1-已选中", required = true) @RequestParam Integer selected) {
        Long userId = getCurrentUserId();
        cartService.selectCart(userId, null, selected);
        return Result.success();
    }

    @ApiOperation("购物车批量选中/取消选中")
    @PutMapping("/cart/select")
    public Result<Void> selectCart(
            @ApiParam(value = "购物车ID列表", required = true) @RequestParam List<Long> ids,
            @ApiParam(value = "是否选中：0-未选中，1-已选中", required = true) @RequestParam Integer selected) {
        Long userId = getCurrentUserId();
        cartService.selectCart(userId, ids, selected);
        return Result.success();
    }
}
