package com.ideaflow.servicelinklite.mybatisplusnativedemo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.DepartmentOrderSummaryReportItem;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserDepartmentReportItem;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserOrderReportItem;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

/**
 * 这是报表查询 Mapper 接口，
 * 用于通过 MyBatis-Plus 自定义 SQL 执行两表关联和三表关联查询，验证 starter 在联表场景下的通用性。
 */
@Mapper
public interface ReportQueryMapper extends BaseMapper<User> {

    /**
     * 查询用户与部门的两表关联明细。
     *
     * @param departmentName 部门名称筛选
     * @param userNameKeyword 用户姓名关键字
     * @return 两表关联结果列表
     */
    @Select({
            "<script>",
            "SELECT",
            "    u.id AS userId,",
            "    u.name AS userName,",
            "    u.age AS age,",
            "    u.email AS email,",
            "    d.id AS departmentId,",
            "    d.dept_code AS departmentCode,",
            "    d.dept_name AS departmentName,",
            "    d.manager_name AS managerName,",
            "    u.create_time AS userCreateTime",
            "FROM mybatis_plus_native_test.sys_user u",
            "LEFT JOIN mybatis_plus_native_test.sys_department d ON d.id = u.dept_id",
            "<where>",
            "    <if test='departmentName != null and departmentName != \"\"'>",
            "        d.dept_name LIKE CONCAT('%', #{departmentName}, '%')",
            "    </if>",
            "    <if test='userNameKeyword != null and userNameKeyword != \"\"'>",
            "        AND u.name LIKE CONCAT('%', #{userNameKeyword}, '%')",
            "    </if>",
            "</where>",
            "ORDER BY d.dept_name ASC, u.id DESC",
            "</script>"
    })
    List<UserDepartmentReportItem> selectUserDepartmentReports(
            @Param("departmentName") String departmentName,
            @Param("userNameKeyword") String userNameKeyword);

    /**
     * 查询用户、订单、部门的三表关联明细。
     *
     * @param userNameKeyword 用户姓名关键字
     * @param orderStatus 订单状态
     * @param minAmount 最小金额
     * @param maxAmount 最大金额
     * @return 三表关联明细列表
     */
    @Select({
            "<script>",
            "SELECT",
            "    o.id AS orderId,",
            "    o.order_no AS orderNo,",
            "    u.id AS userId,",
            "    u.name AS userName,",
            "    u.email AS email,",
            "    d.dept_name AS departmentName,",
            "    o.order_amount AS orderAmount,",
            "    o.order_status AS orderStatus,",
            "    o.remark AS remark,",
            "    o.create_time AS createTime",
            "FROM mybatis_plus_native_test.biz_order o",
            "INNER JOIN mybatis_plus_native_test.sys_user u ON u.id = o.user_id",
            "LEFT JOIN mybatis_plus_native_test.sys_department d ON d.id = u.dept_id",
            "<where>",
            "    <if test='userNameKeyword != null and userNameKeyword != \"\"'>",
            "        u.name LIKE CONCAT('%', #{userNameKeyword}, '%')",
            "    </if>",
            "    <if test='orderStatus != null and orderStatus != \"\"'>",
            "        AND o.order_status = #{orderStatus}",
            "    </if>",
            "    <if test='minAmount != null'>",
            "        AND o.order_amount &gt;= #{minAmount}",
            "    </if>",
            "    <if test='maxAmount != null'>",
            "        AND o.order_amount &lt;= #{maxAmount}",
            "    </if>",
            "</where>",
            "ORDER BY o.id DESC",
            "</script>"
    })
    List<UserOrderReportItem> selectUserOrderReports(
            @Param("userNameKeyword") String userNameKeyword,
            @Param("orderStatus") String orderStatus,
            @Param("minAmount") BigDecimal minAmount,
            @Param("maxAmount") BigDecimal maxAmount);

    /**
     * 查询部门维度的三表聚合统计结果。
     *
     * @param departmentName 部门名称筛选
     * @param minTotalAmount 最小累计金额
     * @return 部门订单汇总列表
     */
    @Select({
            "<script>",
            "SELECT",
            "    d.id AS departmentId,",
            "    d.dept_code AS departmentCode,",
            "    d.dept_name AS departmentName,",
            "    d.manager_name AS managerName,",
            "    COUNT(DISTINCT u.id) AS userCount,",
            "    COUNT(o.id) AS orderCount,",
            "    SUM(CASE WHEN o.order_status = 'PAID' THEN 1 ELSE 0 END) AS paidOrderCount,",
            "    COALESCE(SUM(o.order_amount), 0) AS totalOrderAmount,",
            "    MAX(o.create_time) AS latestOrderTime",
            "FROM mybatis_plus_native_test.sys_department d",
            "LEFT JOIN mybatis_plus_native_test.sys_user u ON u.dept_id = d.id",
            "LEFT JOIN mybatis_plus_native_test.biz_order o ON o.user_id = u.id",
            "<where>",
            "    <if test='departmentName != null and departmentName != \"\"'>",
            "        d.dept_name LIKE CONCAT('%', #{departmentName}, '%')",
            "    </if>",
            "</where>",
            "GROUP BY d.id, d.dept_code, d.dept_name, d.manager_name",
            "<if test='minTotalAmount != null'>",
            "HAVING COALESCE(SUM(o.order_amount), 0) &gt;= #{minTotalAmount}",
            "</if>",
            "ORDER BY totalOrderAmount DESC, d.id ASC",
            "</script>"
    })
    List<DepartmentOrderSummaryReportItem> selectDepartmentOrderSummaryReports(
            @Param("departmentName") String departmentName,
            @Param("minTotalAmount") BigDecimal minTotalAmount);
}
