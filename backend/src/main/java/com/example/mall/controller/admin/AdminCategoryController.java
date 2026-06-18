package com.example.mall.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.mall.annotation.SysLog;
import com.example.mall.common.Result;
import com.example.mall.dto.PageDTO;
import com.example.mall.entity.Category;
import com.example.mall.service.AdminProductService;
import com.example.mall.vo.PageVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "后台-分类管理")
@RestController
@RequestMapping("/admin/category")
public class AdminCategoryController {

    @Autowired
    private AdminProductService adminProductService;

    @ApiOperation("分类列表")
    @GetMapping("/list")
    public Result<PageVO<Category>> list(PageDTO pageDTO,
                                         @ApiParam("搜索关键词") @RequestParam(required = false) String keyword) {
        IPage<Category> page = adminProductService.getCategoryPage(pageDTO, keyword);
        PageVO<Category> pageVO = new PageVO<>();
        pageVO.setPageNum((int) page.getCurrent());
        pageVO.setPageSize((int) page.getSize());
        pageVO.setTotal(page.getTotal());
        pageVO.setPages((int) page.getPages());
        pageVO.setList(page.getRecords());
        return Result.success(pageVO);
    }

    @ApiOperation("分类树")
    @GetMapping("/tree")
    public Result<List<Category>> tree() {
        List<Category> tree = adminProductService.getCategoryTree();
        return Result.success(tree);
    }

    @ApiOperation("分类详情")
    @GetMapping("/{id}")
    public Result<Category> detail(@ApiParam("分类ID") @PathVariable Long id) {
        Category category = adminProductService.getCategoryById(id);
        return Result.success(category);
    }

    @SysLog(module = "分类管理", operation = "新增分类")
    @ApiOperation("新增分类")
    @PostMapping
    public Result<Void> add(@RequestBody Category category) {
        adminProductService.addCategory(category);
        return Result.success();
    }

    @SysLog(module = "分类管理", operation = "修改分类")
    @ApiOperation("修改分类")
    @PutMapping
    public Result<Void> update(@RequestBody Category category) {
        adminProductService.updateCategory(category);
        return Result.success();
    }

    @SysLog(module = "分类管理", operation = "删除分类")
    @ApiOperation("删除分类")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("分类ID") @PathVariable Long id) {
        adminProductService.deleteCategory(id);
        return Result.success();
    }
}
