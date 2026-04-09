package com.ideaflow.servicelinklite.mybatisplusnativedemo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 这是用户实体类，用于映射数据库中的 mybatis_plus_native_test.sys_user 用户表。
 */
@Data
@TableName("mybatis_plus_native_test.sys_user")
public class User implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 用户主键。
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户姓名。
     */
    private String name;

    /**
     * 用户年龄。
     */
    private Integer age;

    /**
     * 用户邮箱。
     */
    private String email;

    /**
     * 用户所属部门主键。
     */
    private Long deptId;

    /**
     * 用户创建时间。
     */
    private LocalDateTime createTime;

    /**
     * 用户更新时间。
     */
    private LocalDateTime updateTime;
}
