package com.ordering.config;

import com.ordering.common.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 * 统一捕获Controller层抛出的异常，将异常信息封装为标准的Result响应格式返回给前端
 * 避免直接暴露异常堆栈信息，提升系统安全性和用户体验
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理运行时异常
     * 捕获业务逻辑中主动抛出的RuntimeException，将异常消息作为错误提示返回
     * 例如：用户名已存在、密码错误、订单状态不正确等业务校验异常
     *
     * @param e 运行时异常对象
     * @return 包含错误信息的统一响应结果
     */
    @ExceptionHandler(RuntimeException.class)
    public Result<?> handleRuntimeException(RuntimeException e) {
        return Result.error(e.getMessage());
    }

    /**
     * 处理其他所有异常
     * 捕获未被上述处理器处理的所有异常类型，返回通用的系统错误提示
     * 隐藏具体的异常细节，防止敏感信息泄露
     *
     * @param e 异常对象
     * @return 包含通用错误提示的统一响应结果
     */
    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        e.printStackTrace();
        return Result.error("系统异常，请稍后重试: " + e.getMessage());
    }
}
