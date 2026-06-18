package com.example.mall.controller.api;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mall.common.Result;
import com.example.mall.dto.PageDTO;
import com.example.mall.entity.Goods;
import com.example.mall.service.GoodsService;
import com.example.mall.vo.PageVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "前台-商品接口")
@RestController
@RequestMapping("/goods")
public class GoodsController {

    @Autowired
    private GoodsService goodsService;

    @ApiOperation("商品列表")
    @GetMapping("/list")
    public Result<PageVO<Goods>> list(PageDTO pageDTO,
                                      @RequestParam(required = false) String keyword,
                                      @RequestParam(required = false) Long categoryId) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getStatus, 1);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Goods::getName, keyword);
        }
        if (categoryId != null) {
            wrapper.eq(Goods::getCategoryId, categoryId);
        }
        wrapper.orderByDesc(Goods::getSort, Goods::getSales);

        Page<Goods> page = goodsService.page(new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize()), wrapper);

        PageVO<Goods> pageVO = new PageVO<>();
        pageVO.setPageNum((int) page.getCurrent());
        pageVO.setPageSize((int) page.getSize());
        pageVO.setTotal(page.getTotal());
        pageVO.setPages((int) page.getPages());
        pageVO.setList(page.getRecords());

        return Result.success(pageVO);
    }

    @ApiOperation("商品详情")
    @GetMapping("/{id}")
    public Result<Goods> detail(@PathVariable Long id) {
        Goods goods = goodsService.getById(id);
        return Result.success(goods);
    }
}
