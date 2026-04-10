package com.ideaflow.servicelinklite.mybatisplusnativedemo.service.impl;

import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.DepartmentOrderSummaryReportItem;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserOrderReportItem;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.service.XmlReportQueryService;
import com.ideaflow.servicelinklite.mybatisplusnativeextension.report.mapper.XmlReportQueryMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 这是 XML 报表查询服务实现类，
 * 用于桥接主包之外的 XML Mapper，验证标准 `@MapperScan` 多包配置在 JVM 和 Native 下都可正常工作。
 */
@Service
public class XmlReportQueryServiceImpl implements XmlReportQueryService {

    /**
     * XML 报表查询 Mapper。
     */
    private final XmlReportQueryMapper xmlReportQueryMapper;

    /**
     * 通过构造器注入 XML 报表查询 Mapper。
     *
     * @param xmlReportQueryMapper XML 报表查询 Mapper
     */
    public XmlReportQueryServiceImpl(XmlReportQueryMapper xmlReportQueryMapper) {
        this.xmlReportQueryMapper = xmlReportQueryMapper;
    }

    /**
     * 使用 XML Mapper 查询用户订单明细。
     *
     * @param departmentName 部门名称筛选
     * @param orderStatus 订单状态筛选
     * @param minAmount 最小订单金额
     * @return 用户订单明细列表
     */
    @Override
    public List<UserOrderReportItem> listUserOrderReportsByXml(String departmentName, String orderStatus, BigDecimal minAmount) {
        return xmlReportQueryMapper.selectUserOrderReportsByXml(departmentName, orderStatus, minAmount);
    }

    /**
     * 使用 XML Mapper 查询部门订单汇总结果。
     *
     * @param managerName 部门负责人名称筛选
     * @param minTotalAmount 最小汇总金额
     * @return 部门订单汇总列表
     */
    @Override
    public List<DepartmentOrderSummaryReportItem> listDepartmentOrderSummariesByXml(
            String managerName,
            BigDecimal minTotalAmount) {
        return xmlReportQueryMapper.selectDepartmentOrderSummariesByXml(managerName, minTotalAmount);
    }
}
