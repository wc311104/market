package com.example.mall.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.mall.annotation.SysLog;
import com.example.mall.common.Result;
import com.example.mall.dto.PageDTO;
import com.example.mall.entity.SysPermission;
import com.example.mall.entity.SysRole;
import com.example.mall.service.AdminUserService;
import com.example.mall.vo.PageVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "后台-角色权限管理")
@RestController
@RequestMapping("/admin")
public class AdminRoleController {

    @Autowired
    private AdminUserService adminUserService;

    @ApiOperation("角色列表")
    @GetMapping("/role/list")
    public Result<PageVO<SysRole>> roleList(PageDTO pageDTO,
                                            @ApiParam("搜索关键词") @RequestParam(required = false) String keyword) {
        IPage<SysRole> page = adminUserService.getRolePage(pageDTO, keyword);
        PageVO<SysRole> pageVO = new PageVO<>();
        pageVO.setPageNum((int) page.getCurrent());
        pageVO.setPageSize((int) page.getSize());
        pageVO.setTotal(page.getTotal());
        pageVO.setPages((int) page.getPages());
        pageVO.setList(page.getRecords());
        return Result.success(pageVO);
    }

    @ApiOperation("角色详情")
    @GetMapping("/role/{id}")
    public Result<SysRole> roleDetail(@ApiParam("角色ID") @PathVariable Long id) {
        SysRole role = adminUserService.getRoleById(id);
        return Result.success(role);
    }

    @SysLog(module = "角色管理", operation = "新增角色")
    @ApiOperation("新增角色")
    @PostMapping("/role")
    public Result<Void> addRole(@RequestBody SysRole role) {
        adminUserService.addRole(role);
        return Result.success();
    }

    @SysLog(module = "角色管理", operation = "修改角色")
    @ApiOperation("修改角色")
    @PutMapping("/role")
    public Result<Void> updateRole(@RequestBody SysRole role) {
        adminUserService.updateRole(role);
        return Result.success();
    }

    @SysLog(module = "角色管理", operation = "删除角色")
    @ApiOperation("删除角色")
    @DeleteMapping("/role/{id}")
    public Result<Void> deleteRole(@ApiParam("角色ID") @PathVariable Long id) {
        adminUserService.deleteRole(id);
        return Result.success();
    }

    @ApiOperation("权限列表")
    @GetMapping("/permission/list")
    public Result<PageVO<SysPermission>> permissionList(PageDTO pageDTO,
                                                        @ApiParam("搜索关键词") @RequestParam(required = false) String keyword) {
        IPage<SysPermission> page = adminUserService.getPermissionPage(pageDTO, keyword);
        PageVO<SysPermission> pageVO = new PageVO<>();
        pageVO.setPageNum((int) page.getCurrent());
        pageVO.setPageSize((int) page.getSize());
        pageVO.setTotal(page.getTotal());
        pageVO.setPages((int) page.getPages());
        pageVO.setList(page.getRecords());
        return Result.success(pageVO);
    }

    @ApiOperation("权限树")
    @GetMapping("/permission/tree")
    public Result<List<SysPermission>> permissionTree() {
        List<SysPermission> tree = adminUserService.getPermissionTree();
        return Result.success(tree);
    }

    @ApiOperation("权限详情")
    @GetMapping("/permission/{id}")
    public Result<SysPermission> permissionDetail(@ApiParam("权限ID") @PathVariable Long id) {
        SysPermission permission = adminUserService.getPermissionById(id);
        return Result.success(permission);
    }

    @SysLog(module = "权限管理", operation = "新增权限")
    @ApiOperation("新增权限")
    @PostMapping("/permission")
    public Result<Void> addPermission(@RequestBody SysPermission permission) {
        adminUserService.addPermission(permission);
        return Result.success();
    }

    @SysLog(module = "权限管理", operation = "修改权限")
    @ApiOperation("修改权限")
    @PutMapping("/permission")
    public Result<Void> updatePermission(@RequestBody SysPermission permission) {
        adminUserService.updatePermission(permission);
        return Result.success();
    }

    @SysLog(module = "权限管理", operation = "删除权限")
    @ApiOperation("删除权限")
    @DeleteMapping("/permission/{id}")
    public Result<Void> deletePermission(@ApiParam("权限ID") @PathVariable Long id) {
        adminUserService.deletePermission(id);
        return Result.success();
    }

    @SysLog(module = "角色管理", operation = "分配角色权限")
    @ApiOperation("分配角色权限")
    @PostMapping("/role/{id}/permission")
    public Result<Void> assignPermission(@ApiParam("角色ID") @PathVariable Long id,
                                         @RequestBody List<Long> permissionIds) {
        adminUserService.assignRolePermission(id, permissionIds);
        return Result.success();
    }

    @ApiOperation("获取角色权限ID列表")
    @GetMapping("/role/{id}/permission")
    public Result<List<Long>> getRolePermissionIds(@ApiParam("角色ID") @PathVariable Long id) {
        List<Long> permissionIds = adminUserService.getRolePermissionIds(id);
        return Result.success(permissionIds);
    }
}
