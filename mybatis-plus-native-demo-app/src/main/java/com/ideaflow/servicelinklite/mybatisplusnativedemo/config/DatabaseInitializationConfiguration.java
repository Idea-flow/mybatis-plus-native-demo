package com.ideaflow.servicelinklite.mybatisplusnativedemo.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * 这是数据库初始化配置类，
 * 用于在应用启动后自动创建示例库表并插入演示数据，避免 Native 模式下依赖外部 SQL 资源加载失败。
 */
@Configuration(proxyBeanMethods = false)
public class DatabaseInitializationConfiguration {

    /**
     * 启动时执行数据库初始化脚本，
     * 用于创建示例数据库、用户表以及默认演示数据。
     *
     * @param jdbcTemplate Spring JDBC 模板
     * @return 应用启动执行器
     */
    @Bean
    ApplicationRunner databaseInitializer(JdbcTemplate jdbcTemplate) {
        return arguments -> {
            for (String sql : getInitializationSqlList()) {
                jdbcTemplate.execute(sql);
            }
            initializeExtendedBusinessData(jdbcTemplate);
        };
    }

    /**
     * 返回数据库初始化 SQL 列表，
     * 通过幂等 SQL 保证重复启动不会产生异常或重复数据。
     *
     * @return 初始化 SQL 列表
     */
    private List<String> getInitializationSqlList() {
        return List.of(
                """
                CREATE DATABASE IF NOT EXISTS mybatis_plus_native_test
                    DEFAULT CHARACTER SET utf8mb4
                    DEFAULT COLLATE utf8mb4_unicode_ci
                """,
                """
                CREATE TABLE IF NOT EXISTS mybatis_plus_native_test.sys_user (
                    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户主键',
                    name VARCHAR(50) NOT NULL COMMENT '用户名',
                    age INT NOT NULL COMMENT '年龄',
                    email VARCHAR(100) NOT NULL COMMENT '邮箱',
                    dept_id BIGINT NULL COMMENT '部门主键',
                    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
                ) COMMENT='用户表示例'
                """,
                """
                INSERT INTO mybatis_plus_native_test.sys_user (name, age, email)
                SELECT '张三', 24, 'zhangsan@example.com'
                WHERE NOT EXISTS (
                    SELECT 1 FROM mybatis_plus_native_test.sys_user WHERE email = 'zhangsan@example.com'
                )
                """,
                """
                INSERT INTO mybatis_plus_native_test.sys_user (name, age, email)
                SELECT '李四', 28, 'lisi@example.com'
                WHERE NOT EXISTS (
                    SELECT 1 FROM mybatis_plus_native_test.sys_user WHERE email = 'lisi@example.com'
                )
                """
        );
    }

    /**
     * 初始化扩展业务数据，
     * 用于补充部门表、订单表以及用户归属部门等演示数据，支持两表和三表关联查询。
     *
     * @param jdbcTemplate Spring JDBC 模板
     */
    private void initializeExtendedBusinessData(JdbcTemplate jdbcTemplate) {
        for (String sql : getExtendedInitializationSqlList(jdbcTemplate)) {
            jdbcTemplate.execute(sql);
        }
    }

    /**
     * 返回扩展业务初始化 SQL 列表。
     * 这里会先检查 `sys_user.dept_id` 是否存在，兼容已有旧表结构的情况。
     *
     * @param jdbcTemplate Spring JDBC 模板
     * @return 扩展初始化 SQL 列表
     */
    private List<String> getExtendedInitializationSqlList(JdbcTemplate jdbcTemplate) {
        List<String> sqlList = new ArrayList<>();
        if (!userDepartmentColumnExists(jdbcTemplate)) {
            sqlList.add("""
                    ALTER TABLE mybatis_plus_native_test.sys_user
                    ADD COLUMN dept_id BIGINT NULL COMMENT '部门主键'
                    """);
        }

        sqlList.add("""
                CREATE TABLE IF NOT EXISTS mybatis_plus_native_test.sys_department (
                    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '部门主键',
                    dept_code VARCHAR(32) NOT NULL UNIQUE COMMENT '部门编码',
                    dept_name VARCHAR(64) NOT NULL COMMENT '部门名称',
                    manager_name VARCHAR(64) NOT NULL COMMENT '部门负责人',
                    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
                ) COMMENT='部门表示例'
                """);

        sqlList.add("""
                CREATE TABLE IF NOT EXISTS mybatis_plus_native_test.biz_order (
                    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单主键',
                    order_no VARCHAR(64) NOT NULL UNIQUE COMMENT '订单编号',
                    user_id BIGINT NOT NULL COMMENT '下单用户主键',
                    order_amount DECIMAL(10, 2) NOT NULL COMMENT '订单金额',
                    order_status VARCHAR(32) NOT NULL COMMENT '订单状态',
                    remark VARCHAR(255) NULL COMMENT '订单备注',
                    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
                ) COMMENT='订单表示例'
                """);

        sqlList.addAll(getDepartmentSeedSqlList());
        sqlList.addAll(getAdditionalUserSeedSqlList());
        sqlList.addAll(getUserDepartmentAssignmentSqlList());
        sqlList.addAll(getOrderSeedSqlList());
        return sqlList;
    }

    /**
     * 判断用户表中是否已经存在 `dept_id` 字段。
     *
     * @param jdbcTemplate Spring JDBC 模板
     * @return 字段是否存在
     */
    private boolean userDepartmentColumnExists(JdbcTemplate jdbcTemplate) {
        Integer count = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(1)
                FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = 'mybatis_plus_native_test'
                  AND TABLE_NAME = 'sys_user'
                  AND COLUMN_NAME = 'dept_id'
                """,
                Integer.class
        );
        return count != null && count > 0;
    }

    /**
     * 返回部门演示数据初始化 SQL 列表。
     *
     * @return 部门演示数据 SQL 列表
     */
    private List<String> getDepartmentSeedSqlList() {
        return List.of(
                """
                INSERT INTO mybatis_plus_native_test.sys_department (dept_code, dept_name, manager_name)
                SELECT 'DEV', '研发部', '王主管'
                WHERE NOT EXISTS (
                    SELECT 1 FROM mybatis_plus_native_test.sys_department WHERE dept_code = 'DEV'
                )
                """,
                """
                INSERT INTO mybatis_plus_native_test.sys_department (dept_code, dept_name, manager_name)
                SELECT 'OPS', '运维部', '赵主管'
                WHERE NOT EXISTS (
                    SELECT 1 FROM mybatis_plus_native_test.sys_department WHERE dept_code = 'OPS'
                )
                """,
                """
                INSERT INTO mybatis_plus_native_test.sys_department (dept_code, dept_name, manager_name)
                SELECT 'SALE', '销售部', '陈主管'
                WHERE NOT EXISTS (
                    SELECT 1 FROM mybatis_plus_native_test.sys_department WHERE dept_code = 'SALE'
                )
                """
        );
    }

    /**
     * 返回额外用户演示数据初始化 SQL 列表。
     *
     * @return 额外用户演示数据 SQL 列表
     */
    private List<String> getAdditionalUserSeedSqlList() {
        return List.of(
                """
                INSERT INTO mybatis_plus_native_test.sys_user (name, age, email)
                SELECT '王五', 31, 'wangwu@example.com'
                WHERE NOT EXISTS (
                    SELECT 1 FROM mybatis_plus_native_test.sys_user WHERE email = 'wangwu@example.com'
                )
                """,
                """
                INSERT INTO mybatis_plus_native_test.sys_user (name, age, email)
                SELECT '赵六', 27, 'zhaoliu@example.com'
                WHERE NOT EXISTS (
                    SELECT 1 FROM mybatis_plus_native_test.sys_user WHERE email = 'zhaoliu@example.com'
                )
                """
        );
    }

    /**
     * 返回用户归属部门初始化 SQL 列表。
     *
     * @return 用户归属部门初始化 SQL 列表
     */
    private List<String> getUserDepartmentAssignmentSqlList() {
        return List.of(
                """
                UPDATE mybatis_plus_native_test.sys_user u
                JOIN mybatis_plus_native_test.sys_department d ON d.dept_code = 'DEV'
                SET u.dept_id = d.id
                WHERE u.email IN ('zhangsan@example.com', 'wangwu@example.com')
                """,
                """
                UPDATE mybatis_plus_native_test.sys_user u
                JOIN mybatis_plus_native_test.sys_department d ON d.dept_code = 'OPS'
                SET u.dept_id = d.id
                WHERE u.email = 'lisi@example.com'
                """,
                """
                UPDATE mybatis_plus_native_test.sys_user u
                JOIN mybatis_plus_native_test.sys_department d ON d.dept_code = 'SALE'
                SET u.dept_id = d.id
                WHERE u.email = 'zhaoliu@example.com'
                """
        );
    }

    /**
     * 返回订单演示数据初始化 SQL 列表。
     *
     * @return 订单演示数据 SQL 列表
     */
    private List<String> getOrderSeedSqlList() {
        return List.of(
                """
                INSERT INTO mybatis_plus_native_test.biz_order (order_no, user_id, order_amount, order_status, remark)
                VALUES (
                    'ORD20260410001',
                    (
                        SELECT u.id
                        FROM mybatis_plus_native_test.sys_user u
                        WHERE u.email = 'zhangsan@example.com'
                        ORDER BY u.id ASC
                        LIMIT 1
                    ),
                    199.00,
                    'PAID',
                    '张三首单支付成功'
                )
                ON DUPLICATE KEY UPDATE
                    user_id = VALUES(user_id),
                    order_amount = VALUES(order_amount),
                    order_status = VALUES(order_status),
                    remark = VALUES(remark)
                """,
                """
                INSERT INTO mybatis_plus_native_test.biz_order (order_no, user_id, order_amount, order_status, remark)
                VALUES (
                    'ORD20260410002',
                    (
                        SELECT u.id
                        FROM mybatis_plus_native_test.sys_user u
                        WHERE u.email = 'zhangsan@example.com'
                        ORDER BY u.id ASC
                        LIMIT 1
                    ),
                    88.50,
                    'NEW',
                    '张三待支付订单'
                )
                ON DUPLICATE KEY UPDATE
                    user_id = VALUES(user_id),
                    order_amount = VALUES(order_amount),
                    order_status = VALUES(order_status),
                    remark = VALUES(remark)
                """,
                """
                INSERT INTO mybatis_plus_native_test.biz_order (order_no, user_id, order_amount, order_status, remark)
                VALUES (
                    'ORD20260410003',
                    (
                        SELECT u.id
                        FROM mybatis_plus_native_test.sys_user u
                        WHERE u.email = 'lisi@example.com'
                        ORDER BY u.id ASC
                        LIMIT 1
                    ),
                    520.00,
                    'PAID',
                    '李四运维服务订单'
                )
                ON DUPLICATE KEY UPDATE
                    user_id = VALUES(user_id),
                    order_amount = VALUES(order_amount),
                    order_status = VALUES(order_status),
                    remark = VALUES(remark)
                """,
                """
                INSERT INTO mybatis_plus_native_test.biz_order (order_no, user_id, order_amount, order_status, remark)
                VALUES (
                    'ORD20260410004',
                    (
                        SELECT u.id
                        FROM mybatis_plus_native_test.sys_user u
                        WHERE u.email = 'wangwu@example.com'
                        ORDER BY u.id ASC
                        LIMIT 1
                    ),
                    1280.00,
                    'PAID',
                    '王五项目交付订单'
                )
                ON DUPLICATE KEY UPDATE
                    user_id = VALUES(user_id),
                    order_amount = VALUES(order_amount),
                    order_status = VALUES(order_status),
                    remark = VALUES(remark)
                """,
                """
                INSERT INTO mybatis_plus_native_test.biz_order (order_no, user_id, order_amount, order_status, remark)
                VALUES (
                    'ORD20260410005',
                    (
                        SELECT u.id
                        FROM mybatis_plus_native_test.sys_user u
                        WHERE u.email = 'zhaoliu@example.com'
                        ORDER BY u.id ASC
                        LIMIT 1
                    ),
                    66.00,
                    'CANCELLED',
                    '赵六取消的测试订单'
                )
                ON DUPLICATE KEY UPDATE
                    user_id = VALUES(user_id),
                    order_amount = VALUES(order_amount),
                    order_status = VALUES(order_status),
                    remark = VALUES(remark)
                """
        );
    }
}
