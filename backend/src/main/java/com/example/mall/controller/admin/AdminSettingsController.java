package com.example.mall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.mall.common.Result;
import com.example.mall.entity.SysConfig;
import com.example.mall.mapper.SysConfigMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/settings")
public class AdminSettingsController {

    @Autowired
    private SysConfigMapper sysConfigMapper;

    @GetMapping("/list")
    public Result<List<SysConfig>> list() {
        return Result.success(sysConfigMapper.selectList(new LambdaQueryWrapper<SysConfig>().orderByAsc(SysConfig::getConfigKey)));
    }

    @PostMapping
    public Result<Void> save(@RequestBody SysConfig config) {
        SysConfig existing = sysConfigMapper.selectOne(new LambdaQueryWrapper<SysConfig>().eq(SysConfig::getConfigKey, config.getConfigKey()));
        if (existing == null) {
            sysConfigMapper.insert(config);
        } else {
            existing.setConfigValue(config.getConfigValue());
            existing.setDescription(config.getDescription());
            sysConfigMapper.updateById(existing);
        }
        return Result.success();
    }
}
