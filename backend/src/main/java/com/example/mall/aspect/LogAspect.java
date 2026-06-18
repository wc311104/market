package com.example.mall.aspect;

import com.alibaba.fastjson2.JSON;
import com.example.mall.annotation.SysLog;
import com.example.mall.service.SysLogService;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;

@Slf4j
@Aspect
@Component
public class LogAspect {

    @Autowired
    private SysLogService sysLogService;

    @Around("@annotation(com.example.mall.annotation.SysLog)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long beginTime = System.currentTimeMillis();
        Object result = null;
        Integer status = 0;
        String errorMsg = null;

        try {
            result = point.proceed();
        } catch (Exception e) {
            status = 1;
            errorMsg = e.getMessage();
            throw e;
        } finally {
            long executionTime = System.currentTimeMillis() - beginTime;
            try {
                saveLog(point, executionTime, status, errorMsg);
            } catch (Exception e) {
                log.error("保存操作日志异常", e);
            }
        }
        return result;
    }

    private void saveLog(ProceedingJoinPoint point, long executionTime, Integer status, String errorMsg) {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        SysLog sysLog = method.getAnnotation(SysLog.class);

        if (sysLog == null) {
            return;
        }

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes != null ? attributes.getRequest() : null;

        Object[] args = point.getArgs();
        Object params = null;
        if (args != null && args.length > 0) {
            try {
                params = args[0];
            } catch (Exception e) {
                params = null;
            }
        }

        String methodName = method.getDeclaringClass().getName() + "." + method.getName();

        sysLogService.saveLog(request, 1L, "admin", sysLog.module(),
                sysLog.operation(), params, executionTime, status, errorMsg);
    }
}
