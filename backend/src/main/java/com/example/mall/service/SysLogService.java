package com.example.mall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.mall.dto.PageDTO;
import com.example.mall.entity.SysLog;

import javax.servlet.http.HttpServletRequest;

public interface SysLogService extends IService<SysLog> {

    IPage<SysLog> getLogPage(PageDTO pageDTO, String keyword, Integer status);

    void saveLog(HttpServletRequest request, Long userId, String username, String module,
                 String operation, Object params, Long executionTime, Integer status, String errorMsg);

    void cleanLog();
}
