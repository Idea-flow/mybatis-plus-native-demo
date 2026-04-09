package com.ideaflow.servicelinklite.mybatisplusnativedemo.service.impl;

import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.DepartmentOrderSummaryReportItem;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserDepartmentReportItem;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserOrderReportItem;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.service.ReportQueryService;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 这是报表查询业务实现类，
 * 用于基于 JdbcTemplate 直接执行多表关联 SQL，给当前示例工程提供更贴近真实业务的联表查询场景。
 */
@Service
public class ReportQueryServiceImpl implements ReportQueryService {

    /**
     * 命名参数 JDBC 模板。
     */
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    /**
     * 通过构造器注入命名参数 JDBC 模板。
     *
     * @param namedParameterJdbcTemplate 命名参数 JDBC 模板
     */
    public ReportQueryServiceImpl(NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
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
        StringBuilder sql = new StringBuilder("""
                SELECT
                    u.id AS user_id,
                    u.name AS user_name,
                    u.age,
                    u.email,
                    d.id AS department_id,
                    d.dept_code AS department_code,
                    d.dept_name AS department_name,
                    d.manager_name,
                    u.create_time AS user_create_time
                FROM mybatis_plus_native_test.sys_user u
                LEFT JOIN mybatis_plus_native_test.sys_department d ON d.id = u.dept_id
                WHERE 1 = 1
                """);

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        appendUserDepartmentFilters(sql, parameters, departmentName, userNameKeyword);
        sql.append(" ORDER BY d.dept_name ASC, u.id DESC");

        return namedParameterJdbcTemplate.query(
                sql.toString(),
                parameters,
                (resultSet, rowNum) -> mapUserDepartmentReportItem(resultSet)
        );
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
        StringBuilder sql = new StringBuilder("""
                SELECT
                    o.id AS order_id,
                    o.order_no,
                    u.id AS user_id,
                    u.name AS user_name,
                    u.email,
                    d.dept_name AS department_name,
                    o.order_amount,
                    o.order_status,
                    o.remark,
                    o.create_time
                FROM mybatis_plus_native_test.biz_order o
                INNER JOIN mybatis_plus_native_test.sys_user u ON u.id = o.user_id
                LEFT JOIN mybatis_plus_native_test.sys_department d ON d.id = u.dept_id
                WHERE 1 = 1
                """);

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        appendUserOrderFilters(sql, parameters, userNameKeyword, orderStatus, minAmount, maxAmount);
        sql.append(" ORDER BY o.id DESC");

        return namedParameterJdbcTemplate.query(
                sql.toString(),
                parameters,
                (resultSet, rowNum) -> mapUserOrderReportItem(resultSet)
        );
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
        StringBuilder sql = new StringBuilder("""
                SELECT
                    d.id AS department_id,
                    d.dept_code AS department_code,
                    d.dept_name AS department_name,
                    d.manager_name,
                    COUNT(DISTINCT u.id) AS user_count,
                    COUNT(o.id) AS order_count,
                    SUM(CASE WHEN o.order_status = 'PAID' THEN 1 ELSE 0 END) AS paid_order_count,
                    COALESCE(SUM(o.order_amount), 0) AS total_order_amount,
                    MAX(o.create_time) AS latest_order_time
                FROM mybatis_plus_native_test.sys_department d
                LEFT JOIN mybatis_plus_native_test.sys_user u ON u.dept_id = d.id
                LEFT JOIN mybatis_plus_native_test.biz_order o ON o.user_id = u.id
                WHERE 1 = 1
                """);

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        if (StringUtils.hasText(departmentName)) {
            sql.append(" AND d.dept_name LIKE :departmentName");
            parameters.addValue("departmentName", "%" + departmentName + "%");
        }
        sql.append("""
                
                GROUP BY d.id, d.dept_code, d.dept_name, d.manager_name
                HAVING 1 = 1
                """);
        if (minTotalAmount != null) {
            sql.append(" AND COALESCE(SUM(o.order_amount), 0) >= :minTotalAmount");
            parameters.addValue("minTotalAmount", minTotalAmount);
        }
        sql.append(" ORDER BY total_order_amount DESC, d.id ASC");

        return namedParameterJdbcTemplate.query(
                sql.toString(),
                parameters,
                (resultSet, rowNum) -> mapDepartmentOrderSummaryReportItem(resultSet)
        );
    }

    /**
     * 拼接用户部门报表的动态过滤条件。
     *
     * @param sql SQL 构建器
     * @param parameters 命名参数集合
     * @param departmentName 部门名称筛选
     * @param userNameKeyword 用户姓名关键字
     */
    private void appendUserDepartmentFilters(
            StringBuilder sql,
            MapSqlParameterSource parameters,
            String departmentName,
            String userNameKeyword) {
        if (StringUtils.hasText(departmentName)) {
            sql.append(" AND d.dept_name LIKE :departmentName");
            parameters.addValue("departmentName", "%" + departmentName + "%");
        }
        if (StringUtils.hasText(userNameKeyword)) {
            sql.append(" AND u.name LIKE :userNameKeyword");
            parameters.addValue("userNameKeyword", "%" + userNameKeyword + "%");
        }
    }

    /**
     * 拼接用户订单报表的动态过滤条件。
     *
     * @param sql SQL 构建器
     * @param parameters 命名参数集合
     * @param userNameKeyword 用户姓名关键字
     * @param orderStatus 订单状态
     * @param minAmount 最小金额
     * @param maxAmount 最大金额
     */
    private void appendUserOrderFilters(
            StringBuilder sql,
            MapSqlParameterSource parameters,
            String userNameKeyword,
            String orderStatus,
            BigDecimal minAmount,
            BigDecimal maxAmount) {
        if (StringUtils.hasText(userNameKeyword)) {
            sql.append(" AND u.name LIKE :userNameKeyword");
            parameters.addValue("userNameKeyword", "%" + userNameKeyword + "%");
        }
        if (StringUtils.hasText(orderStatus)) {
            sql.append(" AND o.order_status = :orderStatus");
            parameters.addValue("orderStatus", orderStatus);
        }
        if (minAmount != null) {
            sql.append(" AND o.order_amount >= :minAmount");
            parameters.addValue("minAmount", minAmount);
        }
        if (maxAmount != null) {
            sql.append(" AND o.order_amount <= :maxAmount");
            parameters.addValue("maxAmount", maxAmount);
        }
    }

    /**
     * 把查询结果映射成用户部门报表对象。
     *
     * @param resultSet 查询结果集
     * @return 用户部门报表对象
     * @throws SQLException 结果集读取异常
     */
    private UserDepartmentReportItem mapUserDepartmentReportItem(ResultSet resultSet) throws SQLException {
        UserDepartmentReportItem item = new UserDepartmentReportItem();
        item.setUserId(resultSet.getLong("user_id"));
        item.setUserName(resultSet.getString("user_name"));
        item.setAge(resultSet.getInt("age"));
        item.setEmail(resultSet.getString("email"));
        item.setDepartmentId(getNullableLong(resultSet, "department_id"));
        item.setDepartmentCode(resultSet.getString("department_code"));
        item.setDepartmentName(resultSet.getString("department_name"));
        item.setManagerName(resultSet.getString("manager_name"));
        item.setUserCreateTime(resultSet.getTimestamp("user_create_time") == null
                ? null
                : resultSet.getTimestamp("user_create_time").toLocalDateTime());
        return item;
    }

    /**
     * 把查询结果映射成用户订单报表对象。
     *
     * @param resultSet 查询结果集
     * @return 用户订单报表对象
     * @throws SQLException 结果集读取异常
     */
    private UserOrderReportItem mapUserOrderReportItem(ResultSet resultSet) throws SQLException {
        UserOrderReportItem item = new UserOrderReportItem();
        item.setOrderId(resultSet.getLong("order_id"));
        item.setOrderNo(resultSet.getString("order_no"));
        item.setUserId(resultSet.getLong("user_id"));
        item.setUserName(resultSet.getString("user_name"));
        item.setEmail(resultSet.getString("email"));
        item.setDepartmentName(resultSet.getString("department_name"));
        item.setOrderAmount(resultSet.getBigDecimal("order_amount"));
        item.setOrderStatus(resultSet.getString("order_status"));
        item.setRemark(resultSet.getString("remark"));
        item.setCreateTime(resultSet.getTimestamp("create_time") == null
                ? null
                : resultSet.getTimestamp("create_time").toLocalDateTime());
        return item;
    }

    /**
     * 把查询结果映射成部门订单汇总对象。
     *
     * @param resultSet 查询结果集
     * @return 部门订单汇总对象
     * @throws SQLException 结果集读取异常
     */
    private DepartmentOrderSummaryReportItem mapDepartmentOrderSummaryReportItem(ResultSet resultSet) throws SQLException {
        DepartmentOrderSummaryReportItem item = new DepartmentOrderSummaryReportItem();
        item.setDepartmentId(resultSet.getLong("department_id"));
        item.setDepartmentCode(resultSet.getString("department_code"));
        item.setDepartmentName(resultSet.getString("department_name"));
        item.setManagerName(resultSet.getString("manager_name"));
        item.setUserCount(resultSet.getLong("user_count"));
        item.setOrderCount(resultSet.getLong("order_count"));
        item.setPaidOrderCount(resultSet.getLong("paid_order_count"));
        item.setTotalOrderAmount(resultSet.getBigDecimal("total_order_amount"));
        item.setLatestOrderTime(resultSet.getTimestamp("latest_order_time") == null
                ? null
                : resultSet.getTimestamp("latest_order_time").toLocalDateTime());
        return item;
    }

    /**
     * 安全读取可为空的 Long 列。
     *
     * @param resultSet 查询结果集
     * @param columnName 列名
     * @return Long 值，为空时返回 null
     * @throws SQLException 结果集读取异常
     */
    private Long getNullableLong(ResultSet resultSet, String columnName) throws SQLException {
        long value = resultSet.getLong(columnName);
        return resultSet.wasNull() ? null : value;
    }
}
