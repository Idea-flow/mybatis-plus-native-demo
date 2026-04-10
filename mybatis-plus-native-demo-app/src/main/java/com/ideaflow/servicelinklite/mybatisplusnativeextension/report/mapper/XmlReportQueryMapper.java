package com.ideaflow.servicelinklite.mybatisplusnativeextension.report.mapper;

import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.DepartmentOrderSummaryReportItem;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserOrderReportItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 这是 XML 报表查询 Mapper 接口，
 * 用于把自定义 SQL 放在主包之外的 XML 文件中，验证 starter 对多包 Mapper 和 XML 资源的 Native 兼容性。
 */
@Mapper
public interface XmlReportQueryMapper {

    /**
     * 使用 XML SQL 查询用户订单明细。
     *
     * @param departmentName 部门名称筛选
     * @param orderStatus 订单状态筛选
     * @param minAmount 最小订单金额
     * @return 用户订单明细列表
     */
    List<UserOrderReportItem> selectUserOrderReportsByXml(
            @Param("departmentName") String departmentName,
            @Param("orderStatus") String orderStatus,
            @Param("minAmount") BigDecimal minAmount);

    /**
     * 使用 XML SQL 查询部门订单汇总。
     *
     * @param managerName 部门负责人名称筛选
     * @param minTotalAmount 最小汇总金额
     * @return 部门订单汇总列表
     */
    List<DepartmentOrderSummaryReportItem> selectDepartmentOrderSummariesByXml(
            @Param("managerName") String managerName,
            @Param("minTotalAmount") BigDecimal minTotalAmount);
}
