package com.ideaflow.servicelinklite.mybatisplusnativedemo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 这是部门订单汇总报表结果类，
 * 用于承接部门、用户、订单三表聚合统计后的汇总数据。
 */
public class DepartmentOrderSummaryReportItem {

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
     * 部门下用户数量。
     */
    private Long userCount;

    /**
     * 部门下订单数量。
     */
    private Long orderCount;

    /**
     * 部门下已支付订单数量。
     */
    private Long paidOrderCount;

    /**
     * 部门订单总金额。
     */
    private BigDecimal totalOrderAmount;

    /**
     * 最近一笔订单时间。
     */
    private LocalDateTime latestOrderTime;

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
     * 返回部门下用户数量。
     *
     * @return 部门下用户数量
     */
    public Long getUserCount() {
        return userCount;
    }

    /**
     * 设置部门下用户数量。
     *
     * @param userCount 部门下用户数量
     */
    public void setUserCount(Long userCount) {
        this.userCount = userCount;
    }

    /**
     * 返回部门下订单数量。
     *
     * @return 部门下订单数量
     */
    public Long getOrderCount() {
        return orderCount;
    }

    /**
     * 设置部门下订单数量。
     *
     * @param orderCount 部门下订单数量
     */
    public void setOrderCount(Long orderCount) {
        this.orderCount = orderCount;
    }

    /**
     * 返回部门下已支付订单数量。
     *
     * @return 部门下已支付订单数量
     */
    public Long getPaidOrderCount() {
        return paidOrderCount;
    }

    /**
     * 设置部门下已支付订单数量。
     *
     * @param paidOrderCount 部门下已支付订单数量
     */
    public void setPaidOrderCount(Long paidOrderCount) {
        this.paidOrderCount = paidOrderCount;
    }

    /**
     * 返回部门订单总金额。
     *
     * @return 部门订单总金额
     */
    public BigDecimal getTotalOrderAmount() {
        return totalOrderAmount;
    }

    /**
     * 设置部门订单总金额。
     *
     * @param totalOrderAmount 部门订单总金额
     */
    public void setTotalOrderAmount(BigDecimal totalOrderAmount) {
        this.totalOrderAmount = totalOrderAmount;
    }

    /**
     * 返回最近一笔订单时间。
     *
     * @return 最近一笔订单时间
     */
    public LocalDateTime getLatestOrderTime() {
        return latestOrderTime;
    }

    /**
     * 设置最近一笔订单时间。
     *
     * @param latestOrderTime 最近一笔订单时间
     */
    public void setLatestOrderTime(LocalDateTime latestOrderTime) {
        this.latestOrderTime = latestOrderTime;
    }
}
