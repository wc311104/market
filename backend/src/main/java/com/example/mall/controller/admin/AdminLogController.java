package com.example.mall.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.mall.common.Result;
import com.example.mall.dto.PageDTO;
import com.example.mall.entity.SysLog;
import com.example.mall.service.SysLogService;
import com.example.mall.vo.PageVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "后台-日志管理")
@RestController
@RequestMapping("/admin/log")
public class AdminLogController {

    @Autowired
    private SysLogService sysLogService;

    @ApiOperation("日志列表")
    @GetMapping("/list")
    public Result<PageVO<SysLog>> list(PageDTO pageDTO,
                                       @ApiParam("搜索关键词") @RequestParam(required = false) String keyword,
                                       @ApiParam("状态：0-成功，1-失败") @RequestParam(required = false) Integer status) {
        IPage<SysLog> page = sysLogService.getLogPage(pageDTO, keyword, status);
        PageVO<SysLog> pageVO = new PageVO<>();
        pageVO.setPageNum((int) page.getCurrent());
        pageVO.setPageSize((int) page.getSize());
        pageVO.setTotal(page.getTotal());
        pageVO.setPages((int) page.getPages());
        pageVO.setList(page.getRecords());
        return Result.success(pageVO);
    }

    @ApiOperation("日志详情")
    @GetMapping("/{id}")
    public Result<SysLog> detail(@ApiParam("日志ID") @PathVariable Long id) {
        SysLog sysLog = sysLogService.getById(id);
        return Result.success(sysLog);
    }

    @com.example.mall.annotation.SysLog(module = "日志管理", operation = "清空日志")
    @ApiOperation("清空日志")
    @DeleteMapping("/clean")
    public Result<Void> clean() {
        sysLogService.cleanLog();
        return Result.success();
    }
}
