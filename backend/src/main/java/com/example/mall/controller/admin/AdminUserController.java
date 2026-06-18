package com.example.mall.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.mall.annotation.SysLog;
import com.example.mall.common.Result;
import com.example.mall.dto.PageDTO;
import com.example.mall.entity.User;
import com.example.mall.service.AdminUserService;
import com.example.mall.vo.PageVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "后台-用户管理")
@RestController
@RequestMapping("/admin/user")
public class AdminUserController {

    @Autowired
    private AdminUserService adminUserService;

    @ApiOperation("用户列表")
    @GetMapping("/list")
    public Result<PageVO<User>> list(PageDTO pageDTO,
                                     @ApiParam("搜索关键词") @RequestParam(required = false) String keyword) {
        IPage<User> page = adminUserService.getUserPage(pageDTO, keyword);
        PageVO<User> pageVO = new PageVO<>();
        pageVO.setPageNum((int) page.getCurrent());
        pageVO.setPageSize((int) page.getSize());
        pageVO.setTotal(page.getTotal());
        pageVO.setPages((int) page.getPages());
        pageVO.setList(page.getRecords());
        return Result.success(pageVO);
    }

    @ApiOperation("用户详情")
    @GetMapping("/{id}")
    public Result<User> detail(@ApiParam("用户ID") @PathVariable Long id) {
        User user = adminUserService.getById(id);
        return Result.success(user);
    }

    @SysLog(module = "用户管理", operation = "新增用户")
    @ApiOperation("新增用户")
    @PostMapping
    public Result<Void> add(@RequestBody User user) {
        adminUserService.addUser(user);
        return Result.success();
    }

    @SysLog(module = "用户管理", operation = "修改用户")
    @ApiOperation("修改用户")
    @PutMapping
    public Result<Void> update(@RequestBody User user) {
        adminUserService.updateUser(user);
        return Result.success();
    }

    @SysLog(module = "用户管理", operation = "删除用户")
    @ApiOperation("删除用户")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("用户ID") @PathVariable Long id) {
        adminUserService.deleteUser(id);
        return Result.success();
    }

    @SysLog(module = "用户管理", operation = "分配用户角色")
    @ApiOperation("分配用户角色")
    @PostMapping("/{id}/role")
    public Result<Void> assignRole(@ApiParam("用户ID") @PathVariable Long id,
                                   @RequestBody List<Long> roleIds) {
        adminUserService.assignUserRole(id, roleIds);
        return Result.success();
    }

    @ApiOperation("获取用户角色ID列表")
    @GetMapping("/{id}/role")
    public Result<List<Long>> getUserRoleIds(@ApiParam("用户ID") @PathVariable Long id) {
        List<Long> roleIds = adminUserService.getUserRoleIds(id);
        return Result.success(roleIds);
    }
}
