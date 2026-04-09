package com.ideaflow.servicelinklite.mybatisplusnativesupport.config;

import com.ideaflow.servicelinklite.mybatisplusnativesupport.aot.MybatisPlusNativeSupportSettings;
import com.ideaflow.servicelinklite.mybatisplusnativesupport.aot.NativeImageClassScanner;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanClassLoaderAware;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.ConstructorArgumentValues;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.boot.autoconfigure.AutoConfigurationPackages;
import org.springframework.core.ResolvableType;
import org.springframework.core.PriorityOrdered;
import org.springframework.beans.factory.config.TypedStringValue;
import org.springframework.util.ClassUtils;

import java.beans.Introspector;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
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
    private final MybatisPlusNativeProperties properties = new MybatisPlusNativeProperties();

    /**
     * Spring BeanFactory。
     */
    private BeanFactory beanFactory;

    /**
     * 当前 BeanClassLoader。
     */
    private ClassLoader beanClassLoader;

    /**
     * 创建 Mapper BeanDefinition 注册后处理器。
     * 这里故意不依赖其他 Spring Bean，
     * 避免在 AOT/Native 启动早期因为类型匹配提前触发 MapperFactoryBean 实例化。
     */
    public MybatisPlusNativeMapperBeanDefinitionRegistryPostProcessor() {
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
        adaptExistingMapperBeanDefinitions(registry);

        if (!properties.isRegisterMappers()) {
            return;
        }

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
        beanDefinition.setAutowireMode(AbstractBeanDefinition.AUTOWIRE_BY_TYPE);
        beanDefinition.setAttribute(FactoryBean.OBJECT_TYPE_ATTRIBUTE, mapperInterface);
        beanDefinition.setLazyInit(true);
        beanDefinition.setInstanceSupplier(() -> createNativeMapperFactoryBean(mapperInterface));
        registry.registerBeanDefinition(beanName, beanDefinition);
    }

    /**
     * 改写容器中已经存在的标准 `MapperFactoryBean` 定义，
     * 把它们统一转换成更适合 AOT/Native 的 `MybatisPlusNativeMapperFactoryBean`。
     *
     * @param registry BeanDefinition 注册表
     */
    private void adaptExistingMapperBeanDefinitions(BeanDefinitionRegistry registry) {
        List<String> beanNames = new ArrayList<>();
        for (String beanName : registry.getBeanDefinitionNames()) {
            beanNames.add(beanName);
        }
        for (String beanName : beanNames) {
            BeanDefinition beanDefinition = registry.getBeanDefinition(beanName);
            if (!isStandardMapperFactoryBean(beanDefinition)) {
                continue;
            }
            Class<?> mapperInterface = resolveMapperInterface(beanDefinition);
            if (mapperInterface == null) {
                continue;
            }
            registry.removeBeanDefinition(beanName);
            registry.registerBeanDefinition(beanName, createNativeMapperBeanDefinition(beanDefinition, mapperInterface));
        }
    }

    /**
     * 判断当前 BeanDefinition 是否是标准 MyBatis Mapper 工厂定义。
     *
     * @param beanDefinition BeanDefinition
     * @return 是否是标准 MapperFactoryBean
     */
    private boolean isStandardMapperFactoryBean(BeanDefinition beanDefinition) {
        if (!(beanDefinition instanceof AbstractBeanDefinition abstractBeanDefinition)) {
            return false;
        }
        Class<?> beanClass = null;
        try {
            beanClass = abstractBeanDefinition.getBeanClass();
        } catch (IllegalStateException ignored) {
        }
        if (beanClass == null) {
            String beanClassName = abstractBeanDefinition.getBeanClassName();
            return "org.mybatis.spring.mapper.MapperFactoryBean".equals(beanClassName);
        }
        return "org.mybatis.spring.mapper.MapperFactoryBean".equals(beanClass.getName());
    }

    /**
     * 从 Mapper BeanDefinition 中解析业务 Mapper 接口类型。
     * 优先读取 `mapperInterface` 属性，其次回退到构造参数。
     *
     * @param beanDefinition BeanDefinition
     * @return Mapper 接口类型，解析失败时返回 `null`
     */
    private Class<?> resolveMapperInterface(BeanDefinition beanDefinition) {
        Object propertyValue = beanDefinition.getPropertyValues().get("mapperInterface");
        Class<?> mapperInterface = resolveMapperInterfaceValue(propertyValue);
        if (mapperInterface != null) {
            return mapperInterface;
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
            return ClassUtils.resolveClassName(className, resolveClassLoader());
        }
        return null;
    }

    /**
     * 基于原始 Mapper BeanDefinition 创建 Native 友好的工厂定义。
     * 这里直接返回一份新的 BeanDefinition，
     * 避免原始 AOT 生成定义中的不可变构造参数集合带来修改异常。
     *
     * @param beanDefinition 原始 BeanDefinition
     * @param mapperInterface Mapper 接口类型
     * @return 新的 Mapper BeanDefinition
     */
    private BeanDefinition createNativeMapperBeanDefinition(BeanDefinition beanDefinition, Class<?> mapperInterface) {
        RootBeanDefinition nativeBeanDefinition = new RootBeanDefinition();
        nativeBeanDefinition.setBeanClass(MybatisPlusNativeMapperFactoryBean.class);
        nativeBeanDefinition.setTargetType(ResolvableType.forClass(mapperInterface));
        nativeBeanDefinition.setAutowireMode(AbstractBeanDefinition.AUTOWIRE_BY_TYPE);
        nativeBeanDefinition.setAttribute(FactoryBean.OBJECT_TYPE_ATTRIBUTE, mapperInterface);
        nativeBeanDefinition.setLazyInit(true);
        nativeBeanDefinition.setInstanceSupplier(() -> createNativeMapperFactoryBean(mapperInterface));

        if (beanDefinition instanceof AbstractBeanDefinition abstractBeanDefinition) {
            nativeBeanDefinition.setPrimary(abstractBeanDefinition.isPrimary());
            nativeBeanDefinition.setScope(abstractBeanDefinition.getScope());
            nativeBeanDefinition.setRole(abstractBeanDefinition.getRole());
            nativeBeanDefinition.setSynthetic(abstractBeanDefinition.isSynthetic());
            nativeBeanDefinition.setAutowireCandidate(abstractBeanDefinition.isAutowireCandidate());
            if (abstractBeanDefinition.getDependsOn() != null) {
                nativeBeanDefinition.setDependsOn(abstractBeanDefinition.getDependsOn());
            }
        }

        if (beanDefinition.getInitMethodName() != null) {
            nativeBeanDefinition.setInitMethodName(beanDefinition.getInitMethodName());
        }
        if (beanDefinition.getDestroyMethodName() != null) {
            nativeBeanDefinition.setDestroyMethodName(beanDefinition.getDestroyMethodName());
        }
        return nativeBeanDefinition;
    }

    /**
     * 创建已写入 Mapper 接口类型的 Native Mapper 工厂 Bean。
     * 通过 `instanceSupplier` 直接完成 `mapperInterface` 初始化，
     * 避免 Native 运行时再次走 Bean 属性绑定链导致装配失败。
     *
     * @param mapperInterface Mapper 接口类型
     * @return Native Mapper 工厂 Bean
     */
    private MybatisPlusNativeMapperFactoryBean<?> createNativeMapperFactoryBean(Class<?> mapperInterface) {
        MybatisPlusNativeMapperFactoryBean<?> factoryBean = new MybatisPlusNativeMapperFactoryBean<>();
        factoryBean.setMapperInterface(mapperInterface);
        return factoryBean;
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
