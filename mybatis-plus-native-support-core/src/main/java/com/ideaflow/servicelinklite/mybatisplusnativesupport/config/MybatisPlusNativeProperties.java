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
     * 是否启用 Starter 内置的 Mapper 自动注册兜底能力。
     * 默认关闭，优先兼容业务项目原本已经存在的 `@Mapper`、`@MapperScan` 等标准 MyBatis-Plus 用法。
     */
    private boolean registerMappers = false;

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

    /**
     * 返回是否启用 Mapper 自动注册兜底能力。
     *
     * @return 是否启用自动注册
     */
    public boolean isRegisterMappers() {
        return registerMappers;
    }

    /**
     * 设置是否启用 Mapper 自动注册兜底能力。
     *
     * @param registerMappers 是否启用自动注册
     */
    public void setRegisterMappers(boolean registerMappers) {
        this.registerMappers = registerMappers;
    }
}
