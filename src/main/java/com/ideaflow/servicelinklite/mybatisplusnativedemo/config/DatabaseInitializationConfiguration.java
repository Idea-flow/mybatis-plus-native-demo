package com.ideaflow.servicelinklite.mybatisplusnativedemo.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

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
}
