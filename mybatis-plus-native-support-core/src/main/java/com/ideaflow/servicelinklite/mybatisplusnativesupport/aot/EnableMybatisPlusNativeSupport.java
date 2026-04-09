package com.ideaflow.servicelinklite.mybatisplusnativesupport.aot;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.ideaflow.servicelinklite.mybatisplusnativesupport.config.MyBatisPlusNativeConfiguration;
import com.ideaflow.servicelinklite.mybatisplusnativesupport.config.MybatisPlusNativeMapperRegistrar;
import org.springframework.context.annotation.Import;

/**
 * 这是 MyBatis-Plus Native 支持模块的启用注解，
 * 用于在启动类上集中声明 Native Image 构建期需要额外扫描的业务包，避免把 AOT 逻辑散落到业务代码中。
 */
@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Import({MyBatisPlusNativeConfiguration.class, MybatisPlusNativeMapperRegistrar.class})
public @interface EnableMybatisPlusNativeSupport {

    /**
     * 声明需要额外参与 Native 扫描的业务包。
     * 默认会自动包含当前启动类所在包，因此这里只需要补充主包之外的共享实体、公共 Mapper 或独立模块包。
     *
     * @return 额外扫描包数组
     */
    String[] scanPackages() default {};
}
