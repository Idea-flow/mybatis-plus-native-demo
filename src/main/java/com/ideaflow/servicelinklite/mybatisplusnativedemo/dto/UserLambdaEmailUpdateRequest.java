package com.ideaflow.servicelinklite.mybatisplusnativedemo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 这是 LambdaUpdateWrapper 邮箱更新请求类，
 * 用于接收按主键更新邮箱接口提交的数据。
 */
@Data
public class UserLambdaEmailUpdateRequest {

    /**
     * 需要更新成的新邮箱。
     */
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;
}
