package com.ideaflow.servicelinklite.mybatisplusnativedemo.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 这是 MyBatis-Plus 插件配置类，
 * 用于注册分页等常用插件，确保分页查询在 JVM 与 Native 模式下都能正常工作。
 */
@Configuration(proxyBeanMethods = false)
public class MyBatisPlusPluginConfiguration {

    /**
     * 注册 MyBatis-Plus 总拦截器，
     * 当前主要启用 MySQL 分页拦截器以支持分页查询能力。
     *
     * @return MyBatis-Plus 总拦截器
     */
    @Bean
    MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }
}
