package com.example.javabigwork.util;

import com.example.javabigwork.entity.staff.Staff;
import jakarta.servlet.http.HttpServletRequest;

public class SessionUtils {
    // 【关键修改】把这里的常量值改成和 LoginController 里存的一模一样
    public static final String KEY_ADMIN = "admin";
    public static final String KEY_STAFF = "staff";

    /**
     * 智能获取当前用户
     */
    public static Staff getCurrentStaff(HttpServletRequest request) {
        // 1. 先尝试从 Header 拿角色标记（这是为了给 Axios 请求用的）
        String roleType = request.getHeader("X-Role-Type");

        if ("admin".equals(roleType)) {
            return (Staff) request.getSession().getAttribute(KEY_ADMIN);
        } else if ("staff".equals(roleType)) {
            return (Staff) request.getSession().getAttribute(KEY_STAFF);
        }

        // 2. 如果 Header 没标记（比如页面直接跳转），就都试一遍
        Staff admin = (Staff) request.getSession().getAttribute(KEY_ADMIN);
        if (admin != null) return admin;

        return (Staff) request.getSession().getAttribute(KEY_STAFF);
    }
}