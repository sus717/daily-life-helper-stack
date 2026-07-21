package com.life.helper.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一全局返回结果封装类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {
    
    /** 状态码 */
    private Integer code;
    
    /** 提示信息 */
    private String msg;
    
    /** 返回数据 */
    private T data;
    
    /** 成功返回（无数据） */
    public static <T> Result<T> success() {
        return new Result<>(200, "操作成功", null);
    }
    
    /** 成功返回（带数据） */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }
    
    /** 成功返回（带自定义消息） */
    public static <T> Result<T> success(String msg, T data) {
        return new Result<>(200, msg, data);
    }
    
    /** 失败返回 */
    public static <T> Result<T> error(String msg) {
        return new Result<>(500, msg, null);
    }
    
    /** 失败返回（带状态码） */
    public static <T> Result<T> error(Integer code, String msg) {
        return new Result<>(code, msg, null);
    }
}
