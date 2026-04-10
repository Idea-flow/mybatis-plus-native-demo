package com.ideaflow.servicelinklite.mybatisplusnativedemo.controller;

import com.ideaflow.servicelinklite.mybatisplusnativedemo.common.ApiResponse;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.DepartmentOrderSummaryReportItem;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserDepartmentReportItem;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserOrderReportItem;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.service.ReportQueryService;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.service.XmlReportQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

/**
 * 这是报表查询控制器类，
 * 用于暴露两表关联和三表关联的演示接口，方便直接做 SQL 联调和业务验证。
 */
@RestController
@RequestMapping("/api/reports")
public class ReportQueryController {

    /**
     * 报表查询业务服务对象。
     */
    private final ReportQueryService reportQueryService;

    /**
     * XML 报表查询业务服务对象。
     */
    private final XmlReportQueryService xmlReportQueryService;

    /**
     * 通过构造器注入报表查询业务服务。
     *
     * @param reportQueryService 报表查询业务服务对象
     * @param xmlReportQueryService XML 报表查询业务服务对象
     */
    public ReportQueryController(
            ReportQueryService reportQueryService,
            XmlReportQueryService xmlReportQueryService) {
        this.reportQueryService = reportQueryService;
        this.xmlReportQueryService = xmlReportQueryService;
    }

    /**
     * 查询用户与部门的两表关联明细。
     *
     * @param departmentName 部门名称筛选
     * @param userNameKeyword 用户姓名关键字
     * @return 两表关联结果
     */
    @GetMapping("/user-departments")
    public ApiResponse<List<UserDepartmentReportItem>> listUserDepartmentReports(
            @RequestParam(required = false) String departmentName,
            @RequestParam(required = false) String userNameKeyword) {
        return ApiResponse.success(
                "两表关联查询成功",
                reportQueryService.listUserDepartmentReports(departmentName, userNameKeyword)
        );
    }

    /**
     * 查询用户、订单、部门的三表关联明细。
     *
     * @param userNameKeyword 用户姓名关键字
     * @param orderStatus 订单状态
     * @param minAmount 最小金额
     * @param maxAmount 最大金额
     * @return 三表关联明细结果
     */
    @GetMapping("/user-orders")
    public ApiResponse<List<UserOrderReportItem>> listUserOrderReports(
            @RequestParam(required = false) String userNameKeyword,
            @RequestParam(required = false) String orderStatus,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount) {
        return ApiResponse.success(
                "三表明细查询成功",
                reportQueryService.listUserOrderReports(userNameKeyword, orderStatus, minAmount, maxAmount)
        );
    }

    /**
     * 查询部门维度的三表聚合统计结果。
     *
     * @param departmentName 部门名称筛选
     * @param minTotalAmount 最小累计金额
     * @return 三表聚合统计结果
     */
    @GetMapping("/department-order-summaries")
    public ApiResponse<List<DepartmentOrderSummaryReportItem>> listDepartmentOrderSummaryReports(
            @RequestParam(required = false) String departmentName,
            @RequestParam(required = false) BigDecimal minTotalAmount) {
        return ApiResponse.success(
                "三表汇总查询成功",
                reportQueryService.listDepartmentOrderSummaryReports(departmentName, minTotalAmount)
        );
    }

    /**
     * 使用 XML Mapper 查询用户订单明细。
     * 该接口用于验证主包之外的 XML Mapper 在 Native 模式下也能正常工作。
     *
     * @param departmentName 部门名称筛选
     * @param orderStatus 订单状态筛选
     * @param minAmount 最小订单金额
     * @return XML 用户订单明细结果
     */
    @GetMapping("/xml/user-orders")
    public ApiResponse<List<UserOrderReportItem>> listUserOrderReportsByXml(
            @RequestParam(required = false) String departmentName,
            @RequestParam(required = false) String orderStatus,
            @RequestParam(required = false) BigDecimal minAmount) {
        return ApiResponse.success(
                "XML 三表明细查询成功",
                xmlReportQueryService.listUserOrderReportsByXml(departmentName, orderStatus, minAmount)
        );
    }

    /**
     * 使用 XML Mapper 查询部门订单汇总。
     * 该接口用于验证多包扫描和 XML 资源加载在 Native 模式下的兼容性。
     *
     * @param managerName 部门负责人名称筛选
     * @param minTotalAmount 最小汇总金额
     * @return XML 部门订单汇总结果
     */
    @GetMapping("/xml/department-order-summaries")
    public ApiResponse<List<DepartmentOrderSummaryReportItem>> listDepartmentOrderSummariesByXml(
            @RequestParam(required = false) String managerName,
            @RequestParam(required = false) BigDecimal minTotalAmount) {
        return ApiResponse.success(
                "XML 三表汇总查询成功",
                xmlReportQueryService.listDepartmentOrderSummariesByXml(managerName, minTotalAmount)
        );
    }
}
