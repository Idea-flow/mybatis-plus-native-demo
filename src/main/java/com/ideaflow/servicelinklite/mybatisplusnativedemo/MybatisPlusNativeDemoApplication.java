package com.ideaflow.servicelinklite.mybatisplusnativedemo;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 这是项目的启动类，负责启动 Spring Boot 应用并扫描 MyBatis-Plus 的 Mapper 接口。
 */
@SpringBootApplication
@MapperScan("com.ideaflow.servicelinklite.mybatisplusnativedemo.mapper")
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
