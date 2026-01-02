package com.example.javabigwork.util;

import com.example.javabigwork.entity.staff.Staff;
import jakarta.servlet.http.HttpServletRequest;

public class SessionUtils {
    public static final String KEY_ADMIN = "SESSION_ADMIN";
    public static final String KEY_STAFF = "SESSION_STAFF";

    /**
     * 智能获取当前用户
     * 根据前端传来的 Header 标记，决定去取哪一个 Session
     */
    public static Staff getCurrentStaff(HttpServletRequest request) {
        String roleType = request.getHeader("X-Role-Type");

        if ("admin".equals(roleType)) {
            // 如果前端说是管理员，就取管理员的箱子
            return (Staff) request.getSession().getAttribute(KEY_ADMIN);
        } else if ("staff".equals(roleType)) {
            // 如果前端说是普通员工，就取员工的箱子
            return (Staff) request.getSession().getAttribute(KEY_STAFF);
        }

        Staff admin = (Staff) request.getSession().getAttribute(KEY_ADMIN);
        if (admin != null) return admin;

        return (Staff) request.getSession().getAttribute(KEY_STAFF);
    }
}