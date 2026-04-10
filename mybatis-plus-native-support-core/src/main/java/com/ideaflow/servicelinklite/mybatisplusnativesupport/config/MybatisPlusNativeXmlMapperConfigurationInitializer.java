package com.ideaflow.servicelinklite.mybatisplusnativesupport.config;

import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.config.ConstructorArgumentValues;
import org.springframework.beans.factory.config.TypedStringValue;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.core.ResolvableType;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.util.ClassUtils;

import java.io.InputStream;

/**
 * 这是 MyBatis-Plus Native XML Mapper 配置初始化器，
 * 用于在 `SqlSessionFactory` 就绪后主动把同包同名的 XML Mapper 解析进 MyBatis Configuration，兜底 Native 模式下的 XML 语句注册。
 */
public class MybatisPlusNativeXmlMapperConfigurationInitializer implements SmartInitializingSingleton {

    /**
     * Spring BeanFactory。
     */
    private final ConfigurableListableBeanFactory beanFactory;

    /**
     * Spring 资源加载器。
     */
    private final ResourceLoader resourceLoader;

    /**
     * MyBatis SqlSessionFactory。
     */
    private final SqlSessionFactory sqlSessionFactory;

    /**
     * 使用 BeanFactory、ResourceLoader 和 SqlSessionFactory 创建初始化器。
     *
     * @param beanFactory Spring BeanFactory
     * @param resourceLoader Spring 资源加载器
     * @param sqlSessionFactory MyBatis SqlSessionFactory
     */
    public MybatisPlusNativeXmlMapperConfigurationInitializer(
            ConfigurableListableBeanFactory beanFactory,
            ResourceLoader resourceLoader,
            SqlSessionFactory sqlSessionFactory) {
        this.beanFactory = beanFactory;
        this.resourceLoader = resourceLoader;
        this.sqlSessionFactory = sqlSessionFactory;
    }

    /**
     * 在所有单例 Bean 初始化完成后执行 XML Mapper 兜底注册。
     */
    @Override
    public void afterSingletonsInstantiated() {
        Configuration configuration = sqlSessionFactory.getConfiguration();
        for (String beanName : beanFactory.getBeanDefinitionNames()) {
            Class<?> mapperInterface = resolveMapperInterface(beanFactory.getBeanDefinition(beanName));
            if (mapperInterface == null) {
                continue;
            }
            String mapperXmlPath = mapperInterface.getName().replace('.', '/').concat(".xml");
            if (configuration.isResourceLoaded(mapperXmlPath)) {
                continue;
            }
            Resource mapperXmlResource = resourceLoader.getResource("classpath:" + mapperXmlPath);
            if (!mapperXmlResource.exists()) {
                continue;
            }
            try (InputStream inputStream = mapperXmlResource.getInputStream()) {
                XMLMapperBuilder xmlMapperBuilder = new XMLMapperBuilder(
                        inputStream,
                        configuration,
                        mapperXmlPath,
                        configuration.getSqlFragments()
                );
                xmlMapperBuilder.parse();
            } catch (Exception exception) {
                throw new IllegalStateException("解析 Native XML Mapper 失败: " + mapperXmlPath, exception);
            }
        }
    }

    /**
     * 从 Mapper BeanDefinition 中解析 Mapper 接口类型。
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

        mapperInterface = resolveMapperInterfaceValue(beanDefinition.getAttribute(org.springframework.beans.factory.FactoryBean.OBJECT_TYPE_ATTRIBUTE));
        if (mapperInterface != null) {
            return mapperInterface;
        }

        if (beanDefinition instanceof AbstractBeanDefinition abstractBeanDefinition) {
            ResolvableType resolvableType = abstractBeanDefinition.getResolvableType();
            mapperInterface = resolveMapperInterfaceValue(resolvableType.resolve());
            if (mapperInterface != null && !org.springframework.beans.factory.FactoryBean.class.isAssignableFrom(mapperInterface)) {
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
