package com.example.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mall.common.BizException;
import com.example.mall.dto.PageDTO;
import com.example.mall.entity.*;
import com.example.mall.mapper.*;
import com.example.mall.service.AdminUserService;
import com.example.mall.utils.PasswordUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AdminUserServiceImpl extends ServiceImpl<UserMapper, User> implements AdminUserService {

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysPermissionMapper sysPermissionMapper;

    @Autowired
    private SysRolePermissionMapper sysRolePermissionMapper;

    @Override
    public IPage<User> getUserPage(PageDTO pageDTO, String keyword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword)
                    .or().like(User::getPhone, keyword);
        }
        wrapper.orderByDesc(User::getCreateTime);
        return page(new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize()), wrapper);
    }

    @Override
    public void addUser(User user) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, user.getUsername());
        if (count(wrapper) > 0) {
            throw new BizException("用户名已存在");
        }
        user.setPassword(PasswordUtil.encode(user.getPassword()));
        user.setStatus(1);
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("user");
        }
        save(user);
    }

    @Override
    public void updateUser(User user) {
        if (StringUtils.hasText(user.getPassword())) {
            user.setPassword(PasswordUtil.encode(user.getPassword()));
        } else {
            user.setPassword(null);
        }
        updateById(user);
    }

    @Override
    public void deleteUser(Long id) {
        removeById(id);
    }

    @Override
    public IPage<SysRole> getRolePage(PageDTO pageDTO, String keyword) {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(SysRole::getName, keyword)
                    .or().like(SysRole::getCode, keyword);
        }
        wrapper.orderByAsc(SysRole::getSort);
        return sysRoleMapper.selectPage(new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize()), wrapper);
    }

    @Override
    public void addRole(SysRole role) {
        role.setStatus(0);
        sysRoleMapper.insert(role);
    }

    @Override
    public void updateRole(SysRole role) {
        sysRoleMapper.updateById(role);
    }

    @Override
    public void deleteRole(Long id) {
        sysRoleMapper.deleteById(id);
        LambdaQueryWrapper<SysRolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRolePermission::getRoleId, id);
        sysRolePermissionMapper.delete(wrapper);
    }

    @Override
    public SysRole getRoleById(Long id) {
        return sysRoleMapper.selectById(id);
    }

    @Override
    public IPage<SysPermission> getPermissionPage(PageDTO pageDTO, String keyword) {
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(SysPermission::getName, keyword)
                    .or().like(SysPermission::getCode, keyword);
        }
        wrapper.orderByAsc(SysPermission::getSort);
        return sysPermissionMapper.selectPage(new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize()), wrapper);
    }

    @Override
    public void addPermission(SysPermission permission) {
        permission.setStatus(0);
        sysPermissionMapper.insert(permission);
    }

    @Override
    public void updatePermission(SysPermission permission) {
        sysPermissionMapper.updateById(permission);
    }

    @Override
    public void deletePermission(Long id) {
        sysPermissionMapper.deleteById(id);
    }

    @Override
    public SysPermission getPermissionById(Long id) {
        return sysPermissionMapper.selectById(id);
    }

    @Override
    public List<SysPermission> getPermissionTree() {
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPermission::getStatus, 0)
                .orderByAsc(SysPermission::getSort);
        List<SysPermission> all = sysPermissionMapper.selectList(wrapper);
        return buildTree(all, 0L);
    }

    private List<SysPermission> buildTree(List<SysPermission> all, Long parentId) {
        List<SysPermission> tree = new ArrayList<>();
        for (SysPermission permission : all) {
            if (parentId.equals(permission.getParentId())) {
                List<SysPermission> children = buildTree(all, permission.getId());
                permission.setChildren(children);
                tree.add(permission);
            }
        }
        return tree;
    }

    @Override
    public void assignRolePermission(Long roleId, List<Long> permissionIds) {
        LambdaQueryWrapper<SysRolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRolePermission::getRoleId, roleId);
        sysRolePermissionMapper.delete(wrapper);

        if (permissionIds != null && !permissionIds.isEmpty()) {
            for (Long permissionId : permissionIds) {
                SysRolePermission rp = new SysRolePermission();
                rp.setRoleId(roleId);
                rp.setPermissionId(permissionId);
                sysRolePermissionMapper.insert(rp);
            }
        }
    }

    @Override
    public List<Long> getRolePermissionIds(Long roleId) {
        LambdaQueryWrapper<SysRolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRolePermission::getRoleId, roleId);
        List<SysRolePermission> list = sysRolePermissionMapper.selectList(wrapper);
        return list.stream().map(SysRolePermission::getPermissionId).collect(Collectors.toList());
    }

    @Override
    public void assignUserRole(Long userId, List<Long> roleIds) {
        User user = getById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        // 使用第一个角色的编码作为用户角色标识
        if (roleIds != null && !roleIds.isEmpty()) {
            SysRole role = sysRoleMapper.selectById(roleIds.get(0));
            if (role != null) {
                user.setRole(role.getCode());
                updateById(user);
            }
        } else {
            user.setRole("user");
            updateById(user);
        }
    }

    @Override
    public List<Long> getUserRoleIds(Long userId) {
        User user = getById(userId);
        if (user == null || user.getRole() == null) {
            return new ArrayList<>();
        }
        // 根据用户角色编码查找对应的角色ID
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getCode, user.getRole());
        SysRole role = sysRoleMapper.selectOne(wrapper);
        if (role != null) {
            List<Long> ids = new ArrayList<>();
            ids.add(role.getId());
            return ids;
        }
        return new ArrayList<>();
    }
}
