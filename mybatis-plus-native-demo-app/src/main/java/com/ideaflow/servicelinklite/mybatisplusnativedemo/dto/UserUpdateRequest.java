package com.ideaflow.servicelinklite.mybatisplusnativedemo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 这是更新用户请求参数类，用于接收修改用户接口提交的数据。
 */
@Data
public class UserUpdateRequest {

    /**
     * 用户姓名。
     */
    @NotBlank(message = "用户名不能为空")
    private String name;

    /**
     * 用户年龄。
     */
    @NotNull(message = "年龄不能为空")
    @Min(value = 0, message = "年龄不能小于 0")
    private Integer age;

    /**
     * 用户邮箱。
     */
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;
}
