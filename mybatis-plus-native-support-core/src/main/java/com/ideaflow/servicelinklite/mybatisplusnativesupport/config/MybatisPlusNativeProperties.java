package com.ideaflow.servicelinklite.mybatisplusnativesupport.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 这是 MyBatis-Plus Native Starter 的配置属性类，
 * 用于给业务项目暴露可选的扩展扫描包与开关配置，尽量减少手写注解和显式装配代码。
 */
@ConfigurationProperties(prefix = "mybatis-plus.native")
public class MybatisPlusNativeProperties {

    /**
     * 是否启用 MyBatis-Plus Native Starter。
     */
    private boolean enabled = true;

    /**
     * 需要额外参与 Mapper 与 Lambda 扫描的业务包。
     */
    private List<String> scanPackages = new ArrayList<>();

    /**
     * 返回 Starter 是否启用。
     *
     * @return 启用状态
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * 设置 Starter 是否启用。
     *
     * @param enabled 启用状态
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 返回需要额外扫描的业务包列表。
     *
     * @return 扫描包列表
     */
    public List<String> getScanPackages() {
        return scanPackages;
    }

    /**
     * 设置需要额外扫描的业务包列表。
     *
     * @param scanPackages 扫描包列表
     */
    public void setScanPackages(List<String> scanPackages) {
        this.scanPackages = scanPackages;
    }
}
