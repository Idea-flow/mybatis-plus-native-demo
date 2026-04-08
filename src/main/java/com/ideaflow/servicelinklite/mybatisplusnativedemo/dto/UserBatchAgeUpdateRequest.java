package com.ideaflow.servicelinklite.mybatisplusnativedemo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 这是 UpdateWrapper 批量年龄更新请求类，
 * 用于接收按名称关键字批量更新年龄接口提交的数据。
 */
@Data
public class UserBatchAgeUpdateRequest {

    /**
     * 用户名关键字。
     */
    @NotBlank(message = "名称关键字不能为空")
    private String nameKeyword;

    /**
     * 需要更新成的新年龄。
     */
    @NotNull(message = "年龄不能为空")
    @Min(value = 0, message = "年龄不能小于 0")
    private Integer age;
}
