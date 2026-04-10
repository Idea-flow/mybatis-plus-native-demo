package com.ideaflow.servicelinklite.mybatisplusnativesupport.starter.autoconfigure;

import com.ideaflow.servicelinklite.mybatisplusnativesupport.config.MyBatisPlusNativeConfiguration;
import com.ideaflow.servicelinklite.mybatisplusnativesupport.config.MybatisPlusNativeMapperBeanDefinitionRegistryPostProcessor;
import com.ideaflow.servicelinklite.mybatisplusnativesupport.config.MybatisPlusNativeProperties;
import com.ideaflow.servicelinklite.mybatisplusnativesupport.config.MybatisPlusNativeXmlMapperConfigurationInitializer;
import com.ideaflow.servicelinklite.mybatisplusnativesupport.config.MybatisPlusNativeXmlMapperLocationCustomizer;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ResourceLoader;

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
     * @return Mapper BeanDefinition 注册后处理器
     */
    @Bean
    public static MybatisPlusNativeMapperBeanDefinitionRegistryPostProcessor
    mybatisPlusNativeMapperBeanDefinitionRegistryPostProcessor() {
        return new MybatisPlusNativeMapperBeanDefinitionRegistryPostProcessor();
    }

    /**
     * 注册 XML Mapper 位置自定义器，
     * 自动补充与 Mapper 接口同包同名的 XML 资源，降低 Native 模式下 `classpath*:` 通配加载的不确定性。
     *
     * @param beanFactory Spring BeanFactory
     * @param resourceLoader Spring 资源加载器
     * @return XML Mapper 位置自定义器
     */
    @Bean
    public MybatisPlusNativeXmlMapperLocationCustomizer mybatisPlusNativeXmlMapperLocationCustomizer(
            ConfigurableListableBeanFactory beanFactory,
            ResourceLoader resourceLoader) {
        return new MybatisPlusNativeXmlMapperLocationCustomizer(beanFactory, resourceLoader);
    }

    /**
     * 注册 XML Mapper 配置初始化器，
     * 在 `SqlSessionFactory` 创建完成后兜底解析同包同名 XML 资源，避免 Native 模式下遗漏 XML statement。
     *
     * @param beanFactory Spring BeanFactory
     * @param resourceLoader Spring 资源加载器
     * @param sqlSessionFactory MyBatis SqlSessionFactory
     * @return XML Mapper 配置初始化器
     */
    @Bean
    public MybatisPlusNativeXmlMapperConfigurationInitializer mybatisPlusNativeXmlMapperConfigurationInitializer(
            ConfigurableListableBeanFactory beanFactory,
            ResourceLoader resourceLoader,
            SqlSessionFactory sqlSessionFactory) {
        return new MybatisPlusNativeXmlMapperConfigurationInitializer(beanFactory, resourceLoader, sqlSessionFactory);
    }
}
