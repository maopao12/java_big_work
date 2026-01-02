package com.example.javabigwork.Interceptor;

import com.example.javabigwork.util.SessionUtils;
import com.example.javabigwork.entity.staff.Staff;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

public class LoginInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 【修改前】只认 "staff"
        // Object user = request.getSession().getAttribute("staff");

        // 【修改后】使用工具类，无论是 "SESSION_ADMIN" 还是 "SESSION_STAFF"，只要有一个在，就算登录成功
        Staff user = SessionUtils.getCurrentStaff(request);

        if(user == null){
            // 如果两个箱子都是空的，说明真没登录，踢回登录页
            response.sendRedirect("/login/login.html");
            return false;
        }
        return true;
    }
}