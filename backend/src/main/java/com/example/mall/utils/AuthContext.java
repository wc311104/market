package com.example.mall.utils;

import com.example.mall.common.BizException;
import com.example.mall.common.ResultCode;
import io.jsonwebtoken.Claims;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

public final class AuthContext {

    private AuthContext() {
    }

    public static Long getUserId() {
        HttpServletRequest request = currentRequest();
        Object userId = request.getAttribute("userId");
        if (userId instanceof Long) {
            return (Long) userId;
        }
        if (userId instanceof Number) {
            return ((Number) userId).longValue();
        }
        throw new BizException(ResultCode.UNAUTHORIZED);
    }

    public static String getUsername() {
        Object username = currentRequest().getAttribute("username");
        return username == null ? "" : String.valueOf(username);
    }

    public static String getRole() {
        Object role = currentRequest().getAttribute("role");
        return role == null ? "" : String.valueOf(role);
    }

    public static void requireRole(String role) {
        String actual = getRole();
        if (!role.equalsIgnoreCase(actual)) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
    }

    private static HttpServletRequest currentRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }
        return attributes.getRequest();
    }

    public static String roleFromClaims(Claims claims) {
        if (claims == null) {
            return "";
        }
        String role = claims.get("role", String.class);
        return role == null ? "" : role;
    }
}
