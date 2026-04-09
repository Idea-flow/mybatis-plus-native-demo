package com.ideaflow.servicelinklite.mybatisplusnativesupport.starter.autoconfigure;

import com.ideaflow.servicelinklite.mybatisplusnativesupport.config.MyBatisPlusNativeConfiguration;
import com.ideaflow.servicelinklite.mybatisplusnativesupport.config.MybatisPlusNativeMapperBeanDefinitionRegistryPostProcessor;
import com.ideaflow.servicelinklite.mybatisplusnativesupport.config.MybatisPlusNativeProperties;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

/**
 * 这是 MyBatis-Plus Native Starter 的自动配置类，
 * 用于在业务项目只引入 starter 依赖时，自动接通 RuntimeHints 与 Mapper 代理注册能力。
 */
@AutoConfiguration
@ConditionalOnClass(SqlSessionFactory.class)
@ConditionalOnProperty(prefix = "mybatis-plus.native", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(MybatisPlusNativeProperties.class)
@Import(MyBatisPlusNativeConfiguration.class)
public class MybatisPlusNativeSupportAutoConfiguration {

    /**
     * 注册 Mapper BeanDefinition 自动注册后处理器，
     * 让业务项目无需额外写启用注解也能按主包自动发现 Mapper 接口。
     *
     * @param properties Starter 属性配置
     * @return Mapper BeanDefinition 注册后处理器
     */
    @Bean
    public static MybatisPlusNativeMapperBeanDefinitionRegistryPostProcessor
    mybatisPlusNativeMapperBeanDefinitionRegistryPostProcessor(MybatisPlusNativeProperties properties) {
        return new MybatisPlusNativeMapperBeanDefinitionRegistryPostProcessor(properties);
    }
}
