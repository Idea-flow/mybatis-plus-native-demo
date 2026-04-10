package com.ideaflow.servicelinklite.mybatisplusnativedemo;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 这是项目的启动类，
 * 用于以标准 MyBatis-Plus 方式启动 Spring Boot 应用并扫描业务 Mapper 接口。
 */
@SpringBootApplication
@MapperScan(basePackages = {
        "com.ideaflow.servicelinklite.mybatisplusnativedemo.mapper",
        "com.ideaflow.servicelinklite.mybatisplusnativeextension.report.mapper"
})
public class MybatisPlusNativeDemoApplication {

    /**
     * 应用主入口方法，用于启动整个 Web 服务。
     *
     * @param args 启动参数
     */
    public static void main(String[] args) {
        SpringApplication.run(MybatisPlusNativeDemoApplication.class, args);
    }

}
