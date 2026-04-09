package com.ideaflow.servicelinklite.mybatisplusnativedemo.service;

import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.DepartmentOrderSummaryReportItem;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserDepartmentReportItem;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserOrderReportItem;

import java.math.BigDecimal;
import java.util.List;

/**
 * 这是报表查询业务接口，
 * 用于定义两表关联和三表关联的示例查询能力，方便直接做本地联调和 SQL 验证。
 */
public interface ReportQueryService {

    /**
     * 查询用户与部门的两表关联明细。
     *
     * @param departmentName 部门名称筛选
     * @param userNameKeyword 用户姓名关键字
     * @return 两表关联结果列表
     */
    List<UserDepartmentReportItem> listUserDepartmentReports(String departmentName, String userNameKeyword);

    /**
     * 查询用户、订单、部门的三表关联明细。
     *
     * @param userNameKeyword 用户姓名关键字
     * @param orderStatus 订单状态
     * @param minAmount 最小金额
     * @param maxAmount 最大金额
     * @return 三表关联明细列表
     */
    List<UserOrderReportItem> listUserOrderReports(
            String userNameKeyword,
            String orderStatus,
            BigDecimal minAmount,
            BigDecimal maxAmount);

    /**
     * 查询部门维度的三表聚合统计结果。
     *
     * @param departmentName 部门名称筛选
     * @param minTotalAmount 最小累计金额
     * @return 部门订单汇总列表
     */
    List<DepartmentOrderSummaryReportItem> listDepartmentOrderSummaryReports(
            String departmentName,
            BigDecimal minTotalAmount);
}
