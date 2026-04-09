package com.ideaflow.servicelinklite.mybatisplusnativesupport.aot;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.util.ClassUtils;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 这是 MyBatis-Plus Native 支持模块的配置对象，
 * 用于统一收口启动类和需要参与 Native 扫描的业务包配置。
 */
public class MybatisPlusNativeSupportSettings {

    /**
     * Native 构建时用于传递启动类的系统属性名。
     */
    public static final String APPLICATION_CLASS_PROPERTY = "mybatis-plus.native.applicationClass";

    /**
     * Native 构建时用于补充扩展扫描包的系统属性名。
     */
    public static final String SCAN_PACKAGES_PROPERTY = "mybatis-plus.native.scan-packages";

    /**
     * 启动类类型。
     */
    private final Class<?> applicationClass;

    /**
     * 需要参与扫描的业务包集合。
     */
    private final Set<String> scanPackages;

    /**
     * 使用启动类和扫描包创建配置对象。
     *
     * @param applicationClass 启动类
     * @param scanPackages 扫描包集合
     */
    public MybatisPlusNativeSupportSettings(Class<?> applicationClass, Set<String> scanPackages) {
        this.applicationClass = applicationClass;
        this.scanPackages = scanPackages;
    }

    /**
     * 根据启动类和启用注解解析 Native 支持配置。
     * 默认会把启动类所在包加入扫描范围，再把注解中声明的扩展包一起合并。
     *
     * @param applicationClass 启动类
     * @return 解析后的模块配置
     */
    public static MybatisPlusNativeSupportSettings fromApplicationClass(Class<?> applicationClass) {
        EnableMybatisPlusNativeSupport annotation =
                applicationClass.getAnnotation(EnableMybatisPlusNativeSupport.class);
        String[] configuredPackages = annotation == null ? new String[0] : annotation.scanPackages();
        return new MybatisPlusNativeSupportSettings(applicationClass, resolveScanPackages(applicationClass, configuredPackages));
    }

    /**
     * 根据导入注解的类元数据解析 Native 支持配置。
     * 该入口主要供 Mapper 自动注册器使用。
     *
     * @param importingClassMetadata 导入当前注解的类元数据
     * @return 解析后的模块配置
     */
    public static MybatisPlusNativeSupportSettings fromImportingClassMetadata(AnnotationMetadata importingClassMetadata) {
        Class<?> applicationClass = ClassUtils.resolveClassName(
                importingClassMetadata.getClassName(),
                ClassUtils.getDefaultClassLoader()
        );
        String[] configuredPackages = new String[0];
        java.util.Map<String, Object> attributes = importingClassMetadata.getAnnotationAttributes(
                EnableMybatisPlusNativeSupport.class.getName(),
                false
        );
        if (attributes != null) {
            Object scanPackages = attributes.get("scanPackages");
            if (scanPackages instanceof String[] values) {
                configuredPackages = values;
            }
        }
        return new MybatisPlusNativeSupportSettings(
                applicationClass,
                resolveScanPackages(applicationClass, configuredPackages)
        );
    }

    /**
     * 根据已经解析好的扫描包集合创建模块配置。
     * 该入口主要给 Starter 自动装配阶段使用。
     *
     * @param scanPackages 扫描包集合
     * @return 模块配置
     */
    public static MybatisPlusNativeSupportSettings fromScanPackages(Set<String> scanPackages) {
        return new MybatisPlusNativeSupportSettings(null, normalizeScanPackages(scanPackages));
    }

    /**
     * 根据 Native 构建参数中的启动类名解析模块配置。
     *
     * @param classLoader Native 构建期类加载器
     * @return 解析后的模块配置
     */
    public static MybatisPlusNativeSupportSettings fromSystemProperty(ClassLoader classLoader) {
        String applicationClassName = System.getProperty(APPLICATION_CLASS_PROPERTY);
        if (applicationClassName == null || applicationClassName.isBlank()) {
            throw new IllegalStateException(
                    "缺少系统属性 " + APPLICATION_CLASS_PROPERTY
                            + "，请在 native-maven-plugin 的 buildArgs 中添加 "
                            + "-Dmybatis-plus.native.applicationClass=${main.class}"
            );
        }
        Class<?> applicationClass = ClassUtils.resolveClassName(applicationClassName, classLoader);
        return fromApplicationClass(applicationClass);
    }

    /**
     * 按扫描包自动发现业务项目中的 Mapper 接口。
     *
     * @param scanner Native 类扫描器
     * @return Mapper 接口集合
     */
    public Set<Class<?>> resolveMapperInterfaces(NativeImageClassScanner scanner) {
        Set<Class<?>> mapperInterfaces = new LinkedHashSet<>();
        for (String scanPackage : scanPackages) {
            mapperInterfaces.addAll(scanner.collectClasses(
                    scanPackage,
                    candidate -> candidate.isInterface()
                            && BaseMapper.class.isAssignableFrom(candidate)
                            && !BaseMapper.class.equals(candidate)
            ));
        }
        return mapperInterfaces;
    }

    /**
     * 获取启动类类型。
     *
     * @return 启动类
     */
    public Class<?> getApplicationClass() {
        return applicationClass;
    }

    /**
     * 获取需要参与扫描的业务包集合。
     *
     * @return 扫描包集合
     */
    public Set<String> getScanPackages() {
        return scanPackages;
    }

    /**
     * 合并默认主包与注解中显式声明的扫描包。
     *
     * @param applicationClass 启动类
     * @param configuredPackages 显式声明的扩展扫描包
     * @return 合并后的扫描包集合
     */
    private static Set<String> resolveScanPackages(Class<?> applicationClass, String[] configuredPackages) {
        Set<String> packages = new LinkedHashSet<>();
        packages.add(applicationClass.getPackageName());
        for (String scanPackage : configuredPackages) {
            if (scanPackage != null && !scanPackage.isBlank()) {
                packages.add(scanPackage);
            }
        }
        packages.addAll(parseScanPackages(System.getProperty(SCAN_PACKAGES_PROPERTY)));
        return normalizeScanPackages(packages);
    }

    /**
     * 解析系统属性中的扩展扫描包。
     *
     * @param configuredValue 系统属性值
     * @return 扩展扫描包集合
     */
    private static Set<String> parseScanPackages(String configuredValue) {
        Set<String> packages = new LinkedHashSet<>();
        if (configuredValue == null || configuredValue.isBlank()) {
            return packages;
        }
        for (String candidate : configuredValue.split(",")) {
            if (candidate != null && !candidate.isBlank()) {
                packages.add(candidate.trim());
            }
        }
        return packages;
    }

    /**
     * 规范化扫描包集合，去掉空值和空白项。
     *
     * @param scanPackages 原始扫描包集合
     * @return 规范化后的扫描包集合
     */
    private static Set<String> normalizeScanPackages(Set<String> scanPackages) {
        Set<String> normalizedPackages = new LinkedHashSet<>();
        for (String scanPackage : scanPackages) {
            if (scanPackage != null && !scanPackage.isBlank()) {
                normalizedPackages.add(scanPackage.trim());
            }
        }
        return normalizedPackages;
    }
}
