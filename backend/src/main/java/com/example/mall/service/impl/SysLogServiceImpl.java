package com.example.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.alibaba.fastjson2.JSON;
import com.example.mall.dto.PageDTO;
import com.example.mall.entity.SysLog;
import com.example.mall.mapper.SysLogMapper;
import com.example.mall.service.SysLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletRequest;

@Slf4j
@Service
public class SysLogServiceImpl extends ServiceImpl<SysLogMapper, SysLog> implements SysLogService {

    @Override
    public IPage<SysLog> getLogPage(PageDTO pageDTO, String keyword, Integer status) {
        LambdaQueryWrapper<SysLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(SysLog::getUsername, keyword)
                    .or().like(SysLog::getModule, keyword)
                    .or().like(SysLog::getOperation, keyword);
        }
        if (status != null) {
            wrapper.eq(SysLog::getStatus, status);
        }
        wrapper.orderByDesc(SysLog::getCreateTime);
        return page(new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize()), wrapper);
    }

    @Async
    @Override
    public void saveLog(HttpServletRequest request, Long userId, String username, String module,
                        String operation, Object params, Long executionTime, Integer status, String errorMsg) {
        try {
            SysLog sysLog = new SysLog();
            sysLog.setUserId(userId);
            sysLog.setUsername(username);
            sysLog.setModule(module);
            sysLog.setOperation(operation);
            if (params != null) {
                String paramsStr = JSON.toJSONString(params);
                if (paramsStr.length() > 2000) {
                    paramsStr = paramsStr.substring(0, 2000) + "...";
                }
                sysLog.setParams(paramsStr);
            }
            sysLog.setExecutionTime(executionTime);
            sysLog.setIp(getIpAddress(request));
            sysLog.setStatus(status);
            sysLog.setErrorMsg(errorMsg);
            save(sysLog);
        } catch (Exception e) {
            log.error("保存操作日志失败", e);
        }
    }

    @Override
    public void cleanLog() {
        remove(null);
    }

    private String getIpAddress(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }
        String ip = request.getHeader("x-forwarded-for");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
