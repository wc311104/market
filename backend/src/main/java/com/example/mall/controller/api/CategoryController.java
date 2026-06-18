package com.example.mall.controller.api;

import com.example.mall.common.Result;
import com.example.mall.service.CategoryService;
import com.example.mall.vo.CategoryVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "前台-分类接口")
@RestController
@RequestMapping("/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @ApiOperation("分类列表")
    @GetMapping("/list")
    public Result<List<CategoryVO>> getCategoryList() {
        List<CategoryVO> categoryList = categoryService.getCategoryTree();
        return Result.success(categoryList);
    }

    @ApiOperation("分类树")
    @GetMapping("/tree")
    public Result<List<CategoryVO>> getCategoryTree() {
        List<CategoryVO> categoryTree = categoryService.getCategoryTree();
        return Result.success(categoryTree);
    }

    @ApiOperation("获取子分类")
    @GetMapping("/children/{parentId}")
    public Result<List<CategoryVO>> getCategoryChildren(@ApiParam(value = "父级分类ID", required = true) @PathVariable Long parentId) {
        List<CategoryVO> categoryList = categoryService.getCategoryByParent(parentId);
        return Result.success(categoryList);
    }
}
