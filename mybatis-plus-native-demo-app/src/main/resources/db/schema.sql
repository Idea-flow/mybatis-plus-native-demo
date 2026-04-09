CREATE DATABASE IF NOT EXISTS mybatis_plus_native_test
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS mybatis_plus_native_test.sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户主键',
    name VARCHAR(50) NOT NULL COMMENT '用户名',
    age INT NOT NULL COMMENT '年龄',
    email VARCHAR(100) NOT NULL COMMENT '邮箱',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='用户表示例';

INSERT INTO mybatis_plus_native_test.sys_user (name, age, email)
SELECT '张三', 24, 'zhangsan@example.com'
WHERE NOT EXISTS (
    SELECT 1 FROM mybatis_plus_native_test.sys_user WHERE email = 'zhangsan@example.com'
);

INSERT INTO mybatis_plus_native_test.sys_user (name, age, email)
SELECT '李四', 28, 'lisi@example.com'
WHERE NOT EXISTS (
    SELECT 1 FROM mybatis_plus_native_test.sys_user WHERE email = 'lisi@example.com'
);
