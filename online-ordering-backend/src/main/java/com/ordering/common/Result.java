package com.ordering.common;

import java.io.Serializable;

/**
 * 统一响应结果封装类
 * 用于统一API接口的返回格式，所有Controller接口均返回此对象
 *
 * @param <T> 返回数据的泛型类型
 */
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 状态码：200表示成功，其他值表示失败 */
    private int code;

    /** 提示信息：描述操作结果的文字说明 */
    private String message;

    /** 返回数据：泛型，可以是任意类型的数据 */
    private T data;

    /**
     * 无参构造方法
     */
    public Result() {
    }

    /**
     * 全参构造方法
     *
     * @param code    状态码
     * @param message 提示信息
     * @param data    返回数据
     */
    public Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /**
     * 成功返回（带数据）
     *
     * @param data 返回的数据
     * @param <T>  数据泛型
     * @return 包含数据的成功结果
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    /**
     * 成功返回（带消息和数据）
     *
     * @param message 自定义成功提示信息
     * @param data    返回的数据
     * @param <T>     数据泛型
     * @return 包含自定义消息和数据的成功结果
     */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(200, message, data);
    }

    /**
     * 成功返回（无数据）
     *
     * @param <T> 数据泛型
     * @return 不包含数据的成功结果
     */
    public static <T> Result<T> success() {
        return new Result<>(200, "操作成功", null);
    }

    /**
     * 失败返回（默认500状态码）
     *
     * @param message 错误提示信息
     * @param <T>     数据泛型
     * @return 包含错误信息的失败结果
     */
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }

    /**
     * 失败返回（自定义状态码）
     *
     * @param code    自定义错误状态码
     * @param message 错误提示信息
     * @param <T>     数据泛型
     * @return 包含自定义状态码和错误信息的失败结果
     */
    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null);
    }

    /**
     * 获取状态码
     *
     * @return 状态码
     */
    public int getCode() {
        return code;
    }

    /**
     * 设置状态码
     *
     * @param code 状态码
     */
    public void setCode(int code) {
        this.code = code;
    }

    /**
     * 获取提示信息
     *
     * @return 提示信息
     */
    public String getMessage() {
        return message;
    }

    /**
     * 设置提示信息
     *
     * @param message 提示信息
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * 获取返回数据
     *
     * @return 返回数据
     */
    public T getData() {
        return data;
    }

    /**
     * 设置返回数据
     *
     * @param data 返回数据
     */
    public void setData(T data) {
        this.data = data;
    }
}
