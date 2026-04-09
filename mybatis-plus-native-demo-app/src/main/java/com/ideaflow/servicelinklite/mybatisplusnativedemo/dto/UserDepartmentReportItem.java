package com.ideaflow.servicelinklite.mybatisplusnativedemo.dto;

import java.time.LocalDateTime;

/**
 * 这是用户与部门两表关联查询结果类，
 * 用于承接用户基础信息和所属部门信息的联合查询结果。
 */
public class UserDepartmentReportItem {

    /**
     * 用户主键。
     */
    private Long userId;

    /**
     * 用户姓名。
     */
    private String userName;

    /**
     * 用户年龄。
     */
    private Integer age;

    /**
     * 用户邮箱。
     */
    private String email;

    /**
     * 部门主键。
     */
    private Long departmentId;

    /**
     * 部门编码。
     */
    private String departmentCode;

    /**
     * 部门名称。
     */
    private String departmentName;

    /**
     * 部门负责人姓名。
     */
    private String managerName;

    /**
     * 用户创建时间。
     */
    private LocalDateTime userCreateTime;

    /**
     * 返回用户主键。
     *
     * @return 用户主键
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置用户主键。
     *
     * @param userId 用户主键
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 返回用户姓名。
     *
     * @return 用户姓名
     */
    public String getUserName() {
        return userName;
    }

    /**
     * 设置用户姓名。
     *
     * @param userName 用户姓名
     */
    public void setUserName(String userName) {
        this.userName = userName;
    }

    /**
     * 返回用户年龄。
     *
     * @return 用户年龄
     */
    public Integer getAge() {
        return age;
    }

    /**
     * 设置用户年龄。
     *
     * @param age 用户年龄
     */
    public void setAge(Integer age) {
        this.age = age;
    }

    /**
     * 返回用户邮箱。
     *
     * @return 用户邮箱
     */
    public String getEmail() {
        return email;
    }

    /**
     * 设置用户邮箱。
     *
     * @param email 用户邮箱
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * 返回部门主键。
     *
     * @return 部门主键
     */
    public Long getDepartmentId() {
        return departmentId;
    }

    /**
     * 设置部门主键。
     *
     * @param departmentId 部门主键
     */
    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    /**
     * 返回部门编码。
     *
     * @return 部门编码
     */
    public String getDepartmentCode() {
        return departmentCode;
    }

    /**
     * 设置部门编码。
     *
     * @param departmentCode 部门编码
     */
    public void setDepartmentCode(String departmentCode) {
        this.departmentCode = departmentCode;
    }

    /**
     * 返回部门名称。
     *
     * @return 部门名称
     */
    public String getDepartmentName() {
        return departmentName;
    }

    /**
     * 设置部门名称。
     *
     * @param departmentName 部门名称
     */
    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    /**
     * 返回部门负责人姓名。
     *
     * @return 部门负责人姓名
     */
    public String getManagerName() {
        return managerName;
    }

    /**
     * 设置部门负责人姓名。
     *
     * @param managerName 部门负责人姓名
     */
    public void setManagerName(String managerName) {
        this.managerName = managerName;
    }

    /**
     * 返回用户创建时间。
     *
     * @return 用户创建时间
     */
    public LocalDateTime getUserCreateTime() {
        return userCreateTime;
    }

    /**
     * 设置用户创建时间。
     *
     * @param userCreateTime 用户创建时间
     */
    public void setUserCreateTime(LocalDateTime userCreateTime) {
        this.userCreateTime = userCreateTime;
    }
}
