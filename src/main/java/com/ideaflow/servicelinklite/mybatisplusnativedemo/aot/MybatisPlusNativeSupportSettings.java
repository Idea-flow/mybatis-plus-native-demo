package com.ideaflow.servicelinklite.mybatisplusnativedemo.aot;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 这是 MyBatis-Plus Native 支持模块的配置对象，
 * 用于统一收口启动类和需要参与 Native 扫描的业务包配置。
 */
public class MybatisPlusNativeSupportSettings {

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
        Set<String> packages = new LinkedHashSet<>();
        packages.add(applicationClass.getPackageName());

        EnableMybatisPlusNativeSupport annotation =
                applicationClass.getAnnotation(EnableMybatisPlusNativeSupport.class);
        if (annotation != null) {
            for (String scanPackage : annotation.scanPackages()) {
                if (scanPackage != null && !scanPackage.isBlank()) {
                    packages.add(scanPackage);
                }
            }
        }
        return new MybatisPlusNativeSupportSettings(applicationClass, packages);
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
}
