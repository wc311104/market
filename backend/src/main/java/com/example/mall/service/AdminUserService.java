package com.example.mall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.mall.dto.PageDTO;
import com.example.mall.entity.SysPermission;
import com.example.mall.entity.SysRole;
import com.example.mall.entity.User;

import java.util.List;

public interface AdminUserService extends IService<User> {

    IPage<User> getUserPage(PageDTO pageDTO, String keyword);

    void addUser(User user);

    void updateUser(User user);

    void deleteUser(Long id);

    IPage<SysRole> getRolePage(PageDTO pageDTO, String keyword);

    void addRole(SysRole role);

    void updateRole(SysRole role);

    void deleteRole(Long id);

    SysRole getRoleById(Long id);

    IPage<SysPermission> getPermissionPage(PageDTO pageDTO, String keyword);

    void addPermission(SysPermission permission);

    void updatePermission(SysPermission permission);

    void deletePermission(Long id);

    SysPermission getPermissionById(Long id);

    List<SysPermission> getPermissionTree();

    void assignRolePermission(Long roleId, List<Long> permissionIds);

    List<Long> getRolePermissionIds(Long roleId);

    void assignUserRole(Long userId, List<Long> roleIds);

    List<Long> getUserRoleIds(Long userId);
}
