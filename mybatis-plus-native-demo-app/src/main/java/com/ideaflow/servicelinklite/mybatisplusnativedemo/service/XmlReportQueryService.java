package com.ideaflow.servicelinklite.mybatisplusnativedemo.service;

import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.DepartmentOrderSummaryReportItem;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserOrderReportItem;

import java.math.BigDecimal;
import java.util.List;

/**
 * 这是 XML 报表查询服务接口，
 * 用于封装位于主包之外的 XML Mapper 查询能力，验证 starter 在多包扫描和 XML SQL 场景下的通用性。
 */
public interface XmlReportQueryService {

    /**
     * 使用 XML Mapper 查询用户订单明细。
     *
     * @param departmentName 部门名称筛选
     * @param orderStatus 订单状态筛选
     * @param minAmount 最小订单金额
     * @return 用户订单明细列表
     */
    List<UserOrderReportItem> listUserOrderReportsByXml(String departmentName, String orderStatus, BigDecimal minAmount);

    /**
     * 使用 XML Mapper 查询部门订单汇总结果。
     *
     * @param managerName 部门负责人名称筛选
     * @param minTotalAmount 最小汇总金额
     * @return 部门订单汇总列表
     */
    List<DepartmentOrderSummaryReportItem> listDepartmentOrderSummariesByXml(String managerName, BigDecimal minTotalAmount);
}
