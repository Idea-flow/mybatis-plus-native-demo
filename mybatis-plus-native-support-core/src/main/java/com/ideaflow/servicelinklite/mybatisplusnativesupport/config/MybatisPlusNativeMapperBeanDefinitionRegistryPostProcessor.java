package com.ideaflow.servicelinklite.mybatisplusnativesupport.config;

import com.ideaflow.servicelinklite.mybatisplusnativesupport.aot.MybatisPlusNativeSupportSettings;
import com.ideaflow.servicelinklite.mybatisplusnativesupport.aot.NativeImageClassScanner;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanClassLoaderAware;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.boot.autoconfigure.AutoConfigurationPackages;
import org.springframework.core.ResolvableType;
import org.springframework.core.PriorityOrdered;
import org.springframework.util.ClassUtils;

import java.beans.Introspector;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 这是 MyBatis-Plus Native 的 BeanDefinition 注册后处理器，
 * 用于在 Starter 自动装配阶段根据 Spring Boot 主包和扩展配置自动注册 Mapper 代理定义。
 */
public class MybatisPlusNativeMapperBeanDefinitionRegistryPostProcessor
        implements BeanDefinitionRegistryPostProcessor, BeanFactoryAware, BeanClassLoaderAware, PriorityOrdered {

    /**
     * Starter 属性配置。
     */
    private final MybatisPlusNativeProperties properties;

    /**
     * Spring BeanFactory。
     */
    private BeanFactory beanFactory;

    /**
     * 当前 BeanClassLoader。
     */
    private ClassLoader beanClassLoader;

    /**
     * 使用 Starter 属性配置创建注册后处理器。
     *
     * @param properties Starter 属性配置
     */
    public MybatisPlusNativeMapperBeanDefinitionRegistryPostProcessor(MybatisPlusNativeProperties properties) {
        this.properties = properties;
    }

    /**
     * 注入 Spring BeanFactory，
     * 以便从 Spring Boot 自动配置包中解析业务主包。
     *
     * @param beanFactory Spring BeanFactory
     * @throws BeansException BeanFactory 注入异常
     */
    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        this.beanFactory = beanFactory;
    }

    /**
     * 注入当前 BeanClassLoader，
     * 供 Native 类扫描器加载业务 Mapper 类型。
     *
     * @param classLoader BeanClassLoader
     */
    @Override
    public void setBeanClassLoader(ClassLoader classLoader) {
        this.beanClassLoader = classLoader;
    }

    /**
     * 在 BeanDefinition 注册阶段自动扫描并注册 Mapper 接口。
     *
     * @param registry BeanDefinition 注册表
     * @throws BeansException 注册过程异常
     */
    @Override
    public void postProcessBeanDefinitionRegistry(BeanDefinitionRegistry registry) throws BeansException {
        Set<String> scanPackages = resolveScanPackages();
        if (scanPackages.isEmpty()) {
            return;
        }

        NativeImageClassScanner scanner = new NativeImageClassScanner(resolveClassLoader());
        MybatisPlusNativeSupportSettings settings = MybatisPlusNativeSupportSettings.fromScanPackages(scanPackages);
        for (Class<?> mapperInterface : settings.resolveMapperInterfaces(scanner)) {
            registerMapperBeanDefinition(registry, mapperInterface);
        }
    }

    /**
     * BeanFactory 后处理阶段当前无需额外逻辑。
     *
     * @param beanFactory 可配置 BeanFactory
     * @throws BeansException 处理异常
     */
    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
    }

    /**
     * 返回较高优先级，
     * 确保 Mapper 代理定义尽早注册完成。
     *
     * @return 顺序值
     */
    @Override
    public int getOrder() {
        return PriorityOrdered.HIGHEST_PRECEDENCE;
    }

    /**
     * 合并 Spring Boot 主包与 Starter 扩展扫描包。
     *
     * @return 最终扫描包集合
     */
    private Set<String> resolveScanPackages() {
        Set<String> scanPackages = new LinkedHashSet<>();
        if (beanFactory != null && AutoConfigurationPackages.has(beanFactory)) {
            scanPackages.addAll(AutoConfigurationPackages.get(beanFactory));
        }
        if (properties.getScanPackages() != null) {
            for (String scanPackage : properties.getScanPackages()) {
                if (scanPackage != null && !scanPackage.isBlank()) {
                    scanPackages.add(scanPackage);
                }
            }
        }
        return scanPackages;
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

        RootBeanDefinition beanDefinition = new RootBeanDefinition();
        beanDefinition.setBeanClass(MybatisPlusNativeMapperFactoryBean.class);
        beanDefinition.setTargetType(ResolvableType.forClass(mapperInterface));
        beanDefinition.getPropertyValues().add("mapperInterface", mapperInterface);
        beanDefinition.setAutowireMode(AbstractBeanDefinition.AUTOWIRE_BY_TYPE);
        beanDefinition.setAttribute(FactoryBean.OBJECT_TYPE_ATTRIBUTE, mapperInterface);
        beanDefinition.setLazyInit(true);
        registry.registerBeanDefinition(beanName, beanDefinition);
    }

    /**
     * 解析当前用于扫描的类加载器。
     *
     * @return 类加载器
     */
    private ClassLoader resolveClassLoader() {
        return beanClassLoader != null ? beanClassLoader : ClassUtils.getDefaultClassLoader();
    }
}
