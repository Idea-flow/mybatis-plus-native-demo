package com.ideaflow.servicelinklite.mybatisplusnativedemo.aot;

import com.ideaflow.servicelinklite.mybatisplusnativedemo.MybatisPlusNativeDemoApplication;
import org.graalvm.nativeimage.hosted.Feature;

/**
 * 这是当前项目的 MyBatis-Plus Native Feature 入口类，
 * 用于把 Native Image 构建期工作委托给统一的基础模块，避免 Native 逻辑散落在业务代码中。
 */
public class MybatisPlusNativeRuntimeFeature implements Feature {

    /**
     * 在 Native Image 分析前注册 MyBatis-Plus 运行所需的关键元数据。
     *
     * @param access GraalVM 提供的分析前访问入口
     */
    @Override
    public void beforeAnalysis(BeforeAnalysisAccess access) {
        NativeImageClassScanner scanner = new NativeImageClassScanner(access.getApplicationClassLoader());
        MybatisPlusNativeSupportSettings settings =
                MybatisPlusNativeSupportSettings.fromApplicationClass(MybatisPlusNativeDemoApplication.class);
        MybatisPlusNativeSupportModule module = new MybatisPlusNativeSupportModule(scanner, settings);
        module.registerAll();
    }
}
