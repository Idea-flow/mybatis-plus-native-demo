package com.ideaflow.servicelinklite.mybatisplusnativesupport.config;

import com.baomidou.mybatisplus.autoconfigure.SqlSessionFactoryBeanCustomizer;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.config.ConstructorArgumentValues;
import org.springframework.beans.factory.config.TypedStringValue;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.core.ResolvableType;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.util.ClassUtils;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 这是 MyBatis-Plus Native XML Mapper 位置自定义器，
 * 用于在 `SqlSessionFactory` 创建前自动补充同包同名的 XML Mapper 资源，提升 Native 模式下 XML SQL 的兼容性。
 */
public class MybatisPlusNativeXmlMapperLocationCustomizer implements SqlSessionFactoryBeanCustomizer {

    /**
     * Spring BeanFactory。
     */
    private final ConfigurableListableBeanFactory beanFactory;

    /**
     * Spring 资源加载器。
     */
    private final ResourceLoader resourceLoader;

    /**
     * 使用 BeanFactory 和 ResourceLoader 创建 XML Mapper 位置自定义器。
     *
     * @param beanFactory Spring BeanFactory
     * @param resourceLoader Spring 资源加载器
     */
    public MybatisPlusNativeXmlMapperLocationCustomizer(
            ConfigurableListableBeanFactory beanFactory,
            ResourceLoader resourceLoader) {
        this.beanFactory = beanFactory;
        this.resourceLoader = resourceLoader;
    }

    /**
     * 在 `SqlSessionFactoryBean` 初始化前补充 Mapper XML 资源。
     *
     * @param factoryBean MyBatis-Plus 的 SqlSessionFactoryBean
     */
    @Override
    public void customize(MybatisSqlSessionFactoryBean factoryBean) {
        Map<String, Resource> mapperXmlResources = new LinkedHashMap<>();
        for (String beanName : beanFactory.getBeanDefinitionNames()) {
            Class<?> mapperInterface = resolveMapperInterface(beanFactory.getBeanDefinition(beanName));
            if (mapperInterface == null) {
                continue;
            }
            String mapperXmlPath = mapperInterface.getName().replace('.', '/').concat(".xml");
            Resource mapperXmlResource = resourceLoader.getResource("classpath:" + mapperXmlPath);
            if (mapperXmlResource.exists()) {
                mapperXmlResources.put(mapperXmlPath, mapperXmlResource);
            }
        }
        if (!mapperXmlResources.isEmpty()) {
            factoryBean.addMapperLocations(mapperXmlResources.values().toArray(Resource[]::new));
        }
    }

    /**
     * 从 Mapper BeanDefinition 中解析 Mapper 接口类型。
     * 这里同时兼容标准 `MapperFactoryBean` 与 Native 替换后的 FactoryBean 定义。
     *
     * @param beanDefinition BeanDefinition
     * @return Mapper 接口类型，解析失败时返回 `null`
     */
    private Class<?> resolveMapperInterface(BeanDefinition beanDefinition) {
        if (!isMapperFactoryBean(beanDefinition)) {
            return null;
        }

        Object propertyValue = beanDefinition.getPropertyValues().get("mapperInterface");
        Class<?> mapperInterface = resolveMapperInterfaceValue(propertyValue);
        if (mapperInterface != null) {
            return mapperInterface;
        }

        mapperInterface = resolveMapperInterfaceValue(beanDefinition.getAttribute(FactoryBean.OBJECT_TYPE_ATTRIBUTE));
        if (mapperInterface != null) {
            return mapperInterface;
        }

        if (beanDefinition instanceof AbstractBeanDefinition abstractBeanDefinition) {
            ResolvableType resolvableType = abstractBeanDefinition.getResolvableType();
            mapperInterface = resolveMapperInterfaceValue(resolvableType.resolve());
            if (mapperInterface != null && !FactoryBean.class.isAssignableFrom(mapperInterface)) {
                return mapperInterface;
            }
        }

        ConstructorArgumentValues constructorArgumentValues = beanDefinition.getConstructorArgumentValues();
        for (ConstructorArgumentValues.ValueHolder valueHolder : constructorArgumentValues.getGenericArgumentValues()) {
            mapperInterface = resolveMapperInterfaceValue(valueHolder.getValue());
            if (mapperInterface != null) {
                return mapperInterface;
            }
        }
        return null;
    }

    /**
     * 判断当前 BeanDefinition 是否是 Mapper FactoryBean。
     *
     * @param beanDefinition BeanDefinition
     * @return 是否是 Mapper FactoryBean
     */
    private boolean isMapperFactoryBean(BeanDefinition beanDefinition) {
        if (!(beanDefinition instanceof AbstractBeanDefinition abstractBeanDefinition)) {
            return false;
        }
        Class<?> beanClass = null;
        try {
            beanClass = abstractBeanDefinition.getBeanClass();
        } catch (IllegalStateException ignored) {
        }
        String beanClassName = beanClass != null ? beanClass.getName() : abstractBeanDefinition.getBeanClassName();
        return "org.mybatis.spring.mapper.MapperFactoryBean".equals(beanClassName)
                || MybatisPlusNativeMapperFactoryBean.class.getName().equals(beanClassName);
    }

    /**
     * 解析单个 Mapper 接口配置值。
     *
     * @param value 配置值
     * @return Mapper 接口类型，无法解析时返回 `null`
     */
    private Class<?> resolveMapperInterfaceValue(Object value) {
        if (value instanceof Class<?> mapperInterface) {
            return mapperInterface;
        }
        if (value instanceof TypedStringValue typedStringValue) {
            return resolveMapperInterfaceValue(typedStringValue.getValue());
        }
        if (value instanceof String className && !className.isBlank()) {
            return ClassUtils.resolveClassName(className, beanFactory.getBeanClassLoader());
        }
        return null;
    }
}
