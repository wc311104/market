package com.example.mall.controller.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mall.common.Result;
import com.example.mall.service.FavoriteService;
import com.example.mall.service.UserService;
import com.example.mall.vo.FavoriteVO;
import com.example.mall.vo.PageVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "前台-收藏接口")
@Slf4j
@RestController
@RequestMapping("/favorite")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @Autowired
    private UserService userService;

    @ApiOperation("收藏列表")
    @GetMapping("/list")
    public Result<PageVO<FavoriteVO>> getFavoriteList(
            @ApiParam(value = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam(value = "每页数量", example = "10") @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = userService.getCurrentUser().getId();
        log.info("获取收藏列表: userId={}, pageNum={}, pageSize={}", userId, pageNum, pageSize);
        Page<FavoriteVO> page = favoriteService.getFavoritePage(userId, pageNum, pageSize);
        log.info("收藏列表查询结果: 总数={}", page.getTotal());

        PageVO<FavoriteVO> pageVO = new PageVO<>();
        pageVO.setPageNum((int) page.getCurrent());
        pageVO.setPageSize((int) page.getSize());
        pageVO.setTotal(page.getTotal());
        pageVO.setPages((int) page.getPages());
        pageVO.setList(page.getRecords());

        return Result.success(pageVO);
    }

    @ApiOperation("添加收藏")
    @PostMapping("/add")
    public Result<Void> addFavorite(@RequestBody java.util.Map<String, Long> body) {
        Long productId = body.get("productId");
        Long userId = userService.getCurrentUser().getId();
        log.info("添加收藏请求: userId={}, productId={}", userId, productId);
        try {
            favoriteService.addFavorite(userId, productId);
            log.info("添加收藏成功: userId={}, productId={}", userId, productId);
            return Result.success();
        } catch (Exception e) {
            log.error("添加收藏失败: userId={}, productId={}, error={}", userId, productId, e.getMessage(), e);
            throw e;
        }
    }

    @ApiOperation("取消收藏")
    @DeleteMapping("/delete/{productId}")
    public Result<Void> deleteFavorite(@ApiParam(value = "商品ID", required = true) @PathVariable Long productId) {
        Long userId = userService.getCurrentUser().getId();
        favoriteService.removeFavorite(userId, productId);
        return Result.success();
    }

    @ApiOperation("检查是否已收藏")
    @GetMapping("/check/{productId}")
    public Result<Boolean> checkFavorite(@ApiParam(value = "商品ID", required = true) @PathVariable Long productId) {
        Long userId = userService.getCurrentUser().getId();
        boolean isFavorite = favoriteService.isFavorite(userId, productId);
        return Result.success(isFavorite);
    }
}
