package com.example.javabigwork.Interceptor;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfigurer implements WebMvcConfigurer {
    @Override
    public void addInterceptors (InterceptorRegistry registry){
        registry.addInterceptor(new LoginInterceptor())
                .addPathPatterns("/**") // 拦截所有路径
                .excludePathPatterns(
                        "/login",             // 登录接口
                        "/login/login.html",  // 登录页面
                        "/register",          // 【新增关键点】必须放行注册接口，否则未登录无法提交申请
                        "/error",             // 错误页
                        "/css/**",            // 静态资源
                        "/js/**",
                        "/images/**",
                        "/lib/**"             // 如果你的静态资源在这个目录下
                );
    }
}