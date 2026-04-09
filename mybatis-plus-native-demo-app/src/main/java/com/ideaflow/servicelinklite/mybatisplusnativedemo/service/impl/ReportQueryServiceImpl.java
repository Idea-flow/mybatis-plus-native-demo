package com.ideaflow.servicelinklite.mybatisplusnativedemo.service.impl;

import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.DepartmentOrderSummaryReportItem;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserDepartmentReportItem;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserOrderReportItem;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.mapper.ReportQueryMapper;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.service.ReportQueryService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 这是报表查询业务实现类，
 * 用于通过 MyBatis-Plus 自定义 Mapper SQL 执行两表关联和三表关联查询，验证 starter 在联表业务中的可用性。
 */
@Service
public class ReportQueryServiceImpl implements ReportQueryService {

    /**
     * 报表查询 Mapper。
     */
    private final ReportQueryMapper reportQueryMapper;

    /**
     * 通过构造器注入报表查询 Mapper。
     *
     * @param reportQueryMapper 报表查询 Mapper
     */
    public ReportQueryServiceImpl(ReportQueryMapper reportQueryMapper) {
        this.reportQueryMapper = reportQueryMapper;
    }

    /**
     * 查询用户与部门的两表关联明细。
     *
     * @param departmentName 部门名称筛选
     * @param userNameKeyword 用户姓名关键字
     * @return 两表关联结果列表
     */
    @Override
    public List<UserDepartmentReportItem> listUserDepartmentReports(String departmentName, String userNameKeyword) {
        return reportQueryMapper.selectUserDepartmentReports(departmentName, userNameKeyword);
    }

    /**
     * 查询用户、订单、部门的三表关联明细。
     *
     * @param userNameKeyword 用户姓名关键字
     * @param orderStatus 订单状态
     * @param minAmount 最小金额
     * @param maxAmount 最大金额
     * @return 三表关联明细列表
     */
    @Override
    public List<UserOrderReportItem> listUserOrderReports(
            String userNameKeyword,
            String orderStatus,
            BigDecimal minAmount,
            BigDecimal maxAmount) {
        return reportQueryMapper.selectUserOrderReports(userNameKeyword, orderStatus, minAmount, maxAmount);
    }

    /**
     * 查询部门维度的三表聚合统计结果。
     *
     * @param departmentName 部门名称筛选
     * @param minTotalAmount 最小累计金额
     * @return 部门订单汇总列表
     */
    @Override
    public List<DepartmentOrderSummaryReportItem> listDepartmentOrderSummaryReports(
            String departmentName,
            BigDecimal minTotalAmount) {
        return reportQueryMapper.selectDepartmentOrderSummaryReports(departmentName, minTotalAmount);
    }
}
