package com.ordering.config;

import com.ordering.interceptor.LoginInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC配置类
 * 负责配置登录拦截器和静态资源映射
 * 拦截器用于验证用户登录状态，静态资源映射用于访问上传的文件
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * 配置拦截器
     * 将LoginInterceptor注册为全局拦截器，拦截所有请求路径
     * 排除认证接口、文件接口和静态资源路径，这些路径无需登录即可访问
     *
     * @param registry 拦截器注册器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new LoginInterceptor())
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/register",
                        "/api/file/**",
                        "/uploads/**",
                        "/static/**",
                        "/error"
                );
    }

    /**
     * 配置静态资源映射
     * 将URL路径 /uploads/** 映射到本地磁盘的上传目录
     * 使得前端可以通过HTTP直接访问上传的图片等文件
     *
     * @param registry 资源处理器注册器
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:./uploads/");
    }
}
