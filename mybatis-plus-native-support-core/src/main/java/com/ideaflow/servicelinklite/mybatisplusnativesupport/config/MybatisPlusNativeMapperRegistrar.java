package com.ideaflow.servicelinklite.mybatisplusnativesupport.config;

import com.ideaflow.servicelinklite.mybatisplusnativesupport.aot.MybatisPlusNativeSupportSettings;
import com.ideaflow.servicelinklite.mybatisplusnativesupport.aot.NativeImageClassScanner;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.GenericBeanDefinition;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.util.ClassUtils;

import java.beans.Introspector;

/**
 * 这是 MyBatis-Plus Native Mapper 注册器，
 * 用于根据启动类和扫描包自动注册 Mapper BeanDefinition，避免每个项目都手写一个个 `@Bean`。
 */
public class MybatisPlusNativeMapperRegistrar implements ImportBeanDefinitionRegistrar {

    /**
     * 按启动类配置自动扫描并注册 Mapper BeanDefinition。
     *
     * @param importingClassMetadata 导入当前注册器的类元数据
     * @param registry Spring BeanDefinition 注册表
     */
    @Override
    public void registerBeanDefinitions(AnnotationMetadata importingClassMetadata, BeanDefinitionRegistry registry) {
        NativeImageClassScanner scanner =
                new NativeImageClassScanner(ClassUtils.getDefaultClassLoader());
        MybatisPlusNativeSupportSettings settings =
                MybatisPlusNativeSupportSettings.fromImportingClassMetadata(importingClassMetadata);
        for (Class<?> mapperInterface : settings.resolveMapperInterfaces(scanner)) {
            registerMapperBeanDefinition(registry, mapperInterface);
        }
    }

    /**
     * 为单个 Mapper 接口注册 FactoryBean 定义。
     *
     * @param registry BeanDefinition 注册表
     * @param mapperInterface Mapper 接口类型
     */
    private void registerMapperBeanDefinition(BeanDefinitionRegistry registry, Class<?> mapperInterface) {
        String beanName = Introspector.decapitalize(ClassUtils.getShortName(mapperInterface));
        if (registry.containsBeanDefinition(beanName)) {
            return;
        }

        GenericBeanDefinition beanDefinition = new GenericBeanDefinition();
        beanDefinition.setBeanClass(MybatisPlusNativeMapperFactoryBean.class);
        beanDefinition.getPropertyValues().add("mapperInterface", mapperInterface);
        beanDefinition.setAutowireMode(AbstractBeanDefinition.AUTOWIRE_BY_TYPE);
        beanDefinition.setAttribute(FactoryBean.OBJECT_TYPE_ATTRIBUTE, mapperInterface);
        registry.registerBeanDefinition(beanName, beanDefinition);
    }
}
