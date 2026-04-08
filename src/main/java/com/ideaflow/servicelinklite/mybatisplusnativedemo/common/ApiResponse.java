package com.ideaflow.servicelinklite.mybatisplusnativedemo.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 这是统一接口响应类，用于规范接口返回的状态、消息和业务数据。
 *
 * @param <T> 接口返回的数据类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {

    /**
     * 表示当前请求是否处理成功。
     */
    private boolean success;

    /**
     * 表示当前请求的提示消息。
     */
    private String message;

    /**
     * 表示当前请求返回的业务数据。
     */
    private T data;

    /**
     * 构建成功响应结果。
     *
     * @param message 成功提示信息
     * @param data 返回数据
     * @param <T> 数据泛型
     * @return 统一成功响应对象
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    /**
     * 构建失败响应结果。
     *
     * @param message 失败提示信息
     * @param <T> 数据泛型
     * @return 统一失败响应对象
     */
    public static <T> ApiResponse<T> fail(String message) {
        return new ApiResponse<>(false, message, null);
    }
}
