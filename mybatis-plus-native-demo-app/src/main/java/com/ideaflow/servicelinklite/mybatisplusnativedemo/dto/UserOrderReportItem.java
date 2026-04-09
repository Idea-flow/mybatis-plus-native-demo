package com.ideaflow.servicelinklite.mybatisplusnativedemo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 这是用户订单三表明细查询结果类，
 * 用于承接用户、部门与订单联合查询后的单条明细数据。
 */
public class UserOrderReportItem {

    /**
     * 订单主键。
     */
    private Long orderId;

    /**
     * 订单编号。
     */
    private String orderNo;

    /**
     * 用户主键。
     */
    private Long userId;

    /**
     * 用户姓名。
     */
    private String userName;

    /**
     * 用户邮箱。
     */
    private String email;

    /**
     * 所属部门名称。
     */
    private String departmentName;

    /**
     * 订单金额。
     */
    private BigDecimal orderAmount;

    /**
     * 订单状态。
     */
    private String orderStatus;

    /**
     * 订单备注。
     */
    private String remark;

    /**
     * 订单创建时间。
     */
    private LocalDateTime createTime;

    /**
     * 返回订单主键。
     *
     * @return 订单主键
     */
    public Long getOrderId() {
        return orderId;
    }

    /**
     * 设置订单主键。
     *
     * @param orderId 订单主键
     */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    /**
     * 返回订单编号。
     *
     * @return 订单编号
     */
    public String getOrderNo() {
        return orderNo;
    }

    /**
     * 设置订单编号。
     *
     * @param orderNo 订单编号
     */
    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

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
     * 返回所属部门名称。
     *
     * @return 所属部门名称
     */
    public String getDepartmentName() {
        return departmentName;
    }

    /**
     * 设置所属部门名称。
     *
     * @param departmentName 所属部门名称
     */
    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    /**
     * 返回订单金额。
     *
     * @return 订单金额
     */
    public BigDecimal getOrderAmount() {
        return orderAmount;
    }

    /**
     * 设置订单金额。
     *
     * @param orderAmount 订单金额
     */
    public void setOrderAmount(BigDecimal orderAmount) {
        this.orderAmount = orderAmount;
    }

    /**
     * 返回订单状态。
     *
     * @return 订单状态
     */
    public String getOrderStatus() {
        return orderStatus;
    }

    /**
     * 设置订单状态。
     *
     * @param orderStatus 订单状态
     */
    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    /**
     * 返回订单备注。
     *
     * @return 订单备注
     */
    public String getRemark() {
        return remark;
    }

    /**
     * 设置订单备注。
     *
     * @param remark 订单备注
     */
    public void setRemark(String remark) {
        this.remark = remark;
    }

    /**
     * 返回订单创建时间。
     *
     * @return 订单创建时间
     */
    public LocalDateTime getCreateTime() {
        return createTime;
    }

    /**
     * 设置订单创建时间。
     *
     * @param createTime 订单创建时间
     */
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
