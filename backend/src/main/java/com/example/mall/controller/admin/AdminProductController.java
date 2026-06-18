package com.example.mall.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.mall.annotation.SysLog;
import com.example.mall.common.Result;
import com.example.mall.dto.PageDTO;
import com.example.mall.entity.Goods;
import com.example.mall.entity.GoodsSku;
import com.example.mall.service.AdminProductService;
import com.example.mall.vo.PageVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "后台-商品管理")
@RestController
@RequestMapping("/admin/product")
public class AdminProductController {

    @Autowired
    private AdminProductService adminProductService;

    @ApiOperation("商品列表")
    @GetMapping("/list")
    public Result<PageVO<Goods>> list(PageDTO pageDTO,
                                      @ApiParam("搜索关键词") @RequestParam(required = false) String keyword,
                                      @ApiParam("分类ID") @RequestParam(required = false) Long categoryId,
                                      @ApiParam("状态") @RequestParam(required = false) Integer status) {
        IPage<Goods> page = adminProductService.getGoodsPage(pageDTO, keyword, categoryId, status);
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
    public Result<Goods> detail(@ApiParam("商品ID") @PathVariable Long id) {
        Goods goods = adminProductService.getById(id);
        return Result.success(goods);
    }

    @SysLog(module = "商品管理", operation = "新增商品")
    @ApiOperation("新增商品")
    @PostMapping
    public Result<Void> add(@RequestBody Goods goods) {
        adminProductService.addGoods(goods);
        return Result.success();
    }

    @SysLog(module = "商品管理", operation = "修改商品")
    @ApiOperation("修改商品")
    @PutMapping
    public Result<Void> update(@RequestBody Goods goods) {
        adminProductService.updateGoods(goods);
        return Result.success();
    }

    @SysLog(module = "商品管理", operation = "删除商品")
    @ApiOperation("删除商品")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("商品ID") @PathVariable Long id) {
        adminProductService.deleteGoods(id);
        return Result.success();
    }

    @SysLog(module = "商品管理", operation = "修改商品状态")
    @ApiOperation("修改商品状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@ApiParam("商品ID") @PathVariable Long id,
                                     @ApiParam("状态") @RequestParam Integer status) {
        adminProductService.updateGoodsStatus(id, status);
        return Result.success();
    }

    @ApiOperation("商品SKU列表")
    @GetMapping("/{id}/sku")
    public Result<List<GoodsSku>> getSkuList(@ApiParam("商品ID") @PathVariable Long id) {
        List<GoodsSku> list = adminProductService.getGoodsSkuList(id);
        return Result.success(list);
    }

    @SysLog(module = "商品管理", operation = "新增SKU")
    @ApiOperation("新增SKU")
    @PostMapping("/sku")
    public Result<Void> addSku(@RequestBody GoodsSku sku) {
        adminProductService.addGoodsSku(sku);
        return Result.success();
    }

    @SysLog(module = "商品管理", operation = "修改SKU")
    @ApiOperation("修改SKU")
    @PutMapping("/sku")
    public Result<Void> updateSku(@RequestBody GoodsSku sku) {
        adminProductService.updateGoodsSku(sku);
        return Result.success();
    }

    @SysLog(module = "商品管理", operation = "删除SKU")
    @ApiOperation("删除SKU")
    @DeleteMapping("/sku/{id}")
    public Result<Void> deleteSku(@ApiParam("SKU ID") @PathVariable Long id) {
        adminProductService.deleteGoodsSku(id);
        return Result.success();
    }

    @SysLog(module = "商品管理", operation = "批量添加SKU")
    @ApiOperation("批量添加SKU")
    @PostMapping("/{id}/sku/batch")
    public Result<Void> batchAddSku(@ApiParam("商品ID") @PathVariable Long id,
                                    @RequestBody List<GoodsSku> skuList) {
        adminProductService.batchAddSku(id, skuList);
        return Result.success();
    }
    @PutMapping("/{id}/review")
    public Result<Void> review(@PathVariable Long id, @RequestBody java.util.Map<String, Object> body) {
        Integer status = Integer.valueOf(String.valueOf(body.get("status")));
        String remark = body.get("remark") == null ? "" : String.valueOf(body.get("remark"));
        adminProductService.reviewGoods(id, status, remark);
        return Result.success();
    }
}
