package com.ordering.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ordering.common.Result;
import com.ordering.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 登录认证拦截器
 * 实现Spring MVC的HandlerInterceptor接口，在请求到达Controller之前进行身份验证
 * 从请求头中获取JWT令牌，验证其有效性，并将用户信息存入请求属性供Controller使用
 */
public class LoginInterceptor implements HandlerInterceptor {

    /** JSON序列化工具，用于将Result对象转换为JSON字符串返回给前端 */
    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 请求预处理方法
     * 在Controller方法执行之前调用，进行JWT令牌的验证
     * 验证通过后将用户ID、用户名、用户类型设置到请求属性中
     * 验证失败则直接返回401状态码和错误信息，阻止请求继续执行
     *
     * @param request  HTTP请求对象
     * @param response HTTP响应对象
     * @param handler  处理器对象
     * @return true-验证通过，继续执行后续处理；false-验证失败，中断请求
     * @throws Exception 处理过程中可能抛出的异常
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        /* OPTIONS预检请求直接放行，支持跨域 */
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = request.getHeader("Authorization");

        /* 令牌为空时返回401未授权 */
        if (token == null || token.isEmpty()) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(objectMapper.writeValueAsString(Result.error(401, "未登录或令牌已过期")));
            return false;
        }

        /* 去除可能存在的Bearer前缀 */
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        try {
            Claims claims = JwtUtil.parseToken(token);

            /* 将用户信息存入请求属性，供Controller方法直接获取 */
            request.setAttribute("userId", Long.valueOf(claims.get("userId").toString()));
            request.setAttribute("username", claims.get("username").toString());
            request.setAttribute("userType", Integer.valueOf(claims.get("userType").toString()));

            return true;
        } catch (Exception e) {
            /* 令牌解析失败（无效或已过期）时返回401 */
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(objectMapper.writeValueAsString(Result.error(401, "未登录或令牌已过期")));
            return false;
        }
    }
}
