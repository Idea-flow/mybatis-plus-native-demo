package com.ideaflow.servicelinklite.mybatisplusnativesupport.aot;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisXMLLanguageDriver;
import com.baomidou.mybatisplus.core.conditions.AbstractLambdaWrapper;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.SharedString;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.segments.AbstractISegmentList;
import com.baomidou.mybatisplus.core.conditions.segments.GroupBySegmentList;
import com.baomidou.mybatisplus.core.conditions.segments.HavingSegmentList;
import com.baomidou.mybatisplus.core.conditions.segments.MergeSegments;
import com.baomidou.mybatisplus.core.conditions.segments.NormalSegmentList;
import com.baomidou.mybatisplus.core.conditions.segments.OrderBySegmentList;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.MapperProxyMetadata;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.core.override.MybatisMapperProxy;
import com.baomidou.mybatisplus.core.override.MybatisMapperProxyFactory;
import com.baomidou.mybatisplus.core.toolkit.MybatisUtils;
import com.baomidou.mybatisplus.core.toolkit.PluginUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import org.apache.ibatis.cache.decorators.FifoCache;
import org.apache.ibatis.cache.decorators.LruCache;
import org.apache.ibatis.cache.decorators.SoftCache;
import org.apache.ibatis.cache.decorators.WeakCache;
import org.apache.ibatis.cache.impl.PerpetualCache;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.executor.parameter.ParameterHandler;
import org.apache.ibatis.executor.resultset.ResultSetHandler;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.javassist.util.proxy.ProxyFactory;
import org.apache.ibatis.javassist.util.proxy.RuntimeSupport;
import org.apache.ibatis.logging.Log;
import org.apache.ibatis.logging.commons.JakartaCommonsLoggingImpl;
import org.apache.ibatis.logging.jdk14.Jdk14LoggingImpl;
import org.apache.ibatis.logging.log4j2.Log4j2Impl;
import org.apache.ibatis.logging.nologging.NoLoggingImpl;
import org.apache.ibatis.logging.slf4j.Slf4jImpl;
import org.apache.ibatis.logging.stdout.StdOutImpl;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.ParameterMapping;
import org.apache.ibatis.reflection.DefaultReflectorFactory;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.scripting.defaults.RawLanguageDriver;
import org.apache.ibatis.scripting.xmltags.XMLLanguageDriver;
import org.graalvm.nativeimage.hosted.RuntimeProxyCreation;
import org.graalvm.nativeimage.hosted.RuntimeReflection;
import org.graalvm.nativeimage.hosted.RuntimeResourceAccess;
import org.graalvm.nativeimage.hosted.RuntimeSerialization;

import java.lang.invoke.SerializedLambda;
import java.util.Set;
import java.util.stream.Stream;

/**
 * 这是 MyBatis-Plus Native 支持基础模块，
 * 用于集中维护 Native Image 构建期所需的 Lambda、Wrapper、分页和 MyBatis 基础设施注册逻辑。
 */
public class MybatisPlusNativeSupportModule {

    /**
     * Native 构建期类扫描器。
     */
    private final NativeImageClassScanner scanner;

    /**
     * Native 支持配置。
     */
    private final MybatisPlusNativeSupportSettings settings;

    /**
     * 使用扫描器和配置对象创建模块实例。
     *
     * @param scanner Native 构建期类扫描器
     * @param settings Native 支持配置
     */
    public MybatisPlusNativeSupportModule(
            NativeImageClassScanner scanner,
            MybatisPlusNativeSupportSettings settings
    ) {
        this.scanner = scanner;
        this.settings = settings;
    }

    /**
     * 执行 MyBatis-Plus Native 基础模块注册。
     * 该方法会统一注册 Lambda、Wrapper、分页和 MyBatis 基础设施所需的 Native 元数据。
     */
    public void registerAll() {
        registerLambdaSupport();
        registerMapperSupport();
        registerWrapperSupport();
        registerMyBatisInfrastructure();
    }

    /**
     * 注册 Lambda 相关的序列化支持。
     * 这里会按配置扫描业务包，并把包含 `$deserializeLambda$` 的类注册成 Lambda capturing class。
     */
    public void registerLambdaSupport() {
        RuntimeSerialization.register(SerializedLambda.class);
        RuntimeSerialization.register(SFunction.class);

        for (String scanPackage : settings.getScanPackages()) {
            Set<Class<?>> applicationClasses = scanner.collectClasses(scanPackage);
            for (Class<?> applicationClass : applicationClasses) {
                registerReflection(applicationClass);
                if (scanner.isLambdaCapturingClass(applicationClass)) {
                    RuntimeSerialization.registerLambdaCapturingClass(applicationClass);
                }
            }
        }
    }

    /**
     * 注册 Mapper 接口的反射与代理支持。
     * 该方法会自动扫描业务项目中的 `BaseMapper` 子接口，
     * 让可复用模块迁移到其他项目时无需继续维护手工 Mapper 列表。
     */
    public void registerMapperSupport() {
        for (Class<?> mapperInterface : settings.resolveMapperInterfaces(scanner)) {
            registerReflection(mapperInterface);
            registerProxy(mapperInterface);
            registerMapperXmlResource(mapperInterface);
        }
    }

    /**
     * 注册 Wrapper 与分页体系所需的反射信息。
     * 除了当前项目第一批常用能力，也会一并扫描并注册 MyBatis-Plus 的 Wrapper 子类。
     */
    public void registerWrapperSupport() {
        Stream.of(
                Wrapper.class,
                AbstractWrapper.class,
                AbstractLambdaWrapper.class,
                QueryWrapper.class,
                LambdaQueryWrapper.class,
                UpdateWrapper.class,
                LambdaUpdateWrapper.class,
                Wrappers.class,
                SharedString.class,
                MergeSegments.class,
                AbstractISegmentList.class,
                NormalSegmentList.class,
                GroupBySegmentList.class,
                HavingSegmentList.class,
                OrderBySegmentList.class,
                IPage.class,
                Page.class,
                PageDTO.class,
                OrderItem.class,
                MybatisPlusInterceptor.class,
                PaginationInnerInterceptor.class
        ).forEach(this::registerReflection);

        registerReflection(scanner.loadClass("com.baomidou.mybatisplus.core.toolkit.LambdaUtils"));
        registerReflection(scanner.loadClass("com.baomidou.mybatisplus.core.toolkit.Wrappers$EmptyWrapper"));

        Set<Class<?>> wrapperTypes = scanner.collectClasses(
                "com.baomidou.mybatisplus",
                wrapperType -> Wrapper.class.isAssignableFrom(wrapperType)
        );
        for (Class<?> wrapperType : wrapperTypes) {
            registerReflection(wrapperType);
        }
    }

    /**
     * 注册 MyBatis 基础设施所需的反射与动态代理支持。
     */
    public void registerMyBatisInfrastructure() {
        Stream.of(
                RawLanguageDriver.class,
                XMLLanguageDriver.class,
                MybatisXMLLanguageDriver.class,
                RuntimeSupport.class,
                ProxyFactory.class,
                Slf4jImpl.class,
                Log.class,
                JakartaCommonsLoggingImpl.class,
                Log4j2Impl.class,
                Jdk14LoggingImpl.class,
                StdOutImpl.class,
                NoLoggingImpl.class,
                MybatisConfiguration.class,
                MybatisUtils.class,
                PluginUtils.class,
                PluginUtils.MPBoundSql.class,
                PluginUtils.MPStatementHandler.class,
                MapperProxyMetadata.class,
                MybatisMapperProxy.class,
                MybatisMapperProxyFactory.class,
                BoundSql.class,
                ParameterMapping.class,
                MetaObject.class,
                DefaultReflectorFactory.class,
                PerpetualCache.class,
                FifoCache.class,
                LruCache.class,
                SoftCache.class,
                WeakCache.class
        ).forEach(this::registerReflection);

        Stream.of(
                Executor.class,
                ParameterHandler.class,
                ResultSetHandler.class,
                StatementHandler.class,
                SFunction.class
        ).forEach(this::registerProxy);

        registerResource(MybatisPlusNativeSupportModule.class.getModule(), "org/apache/ibatis/builder/xml/mybatis-3-mapper.dtd");
        registerResource(MybatisPlusNativeSupportModule.class.getModule(), "org/apache/ibatis/builder/xml/mybatis-3-config.dtd");
        registerResource(MybatisPlusNativeSupportModule.class.getModule(), "org/apache/ibatis/builder/xml/mybatis-mapper.xsd");
        registerResource(MybatisPlusNativeSupportModule.class.getModule(), "org/apache/ibatis/builder/xml/mybatis-config.xsd");
    }

    /**
     * 为指定类型注册完整反射访问权限。
     *
     * @param type 待注册的类型
     */
    public void registerReflection(Class<?> type) {
        if (type == null) {
            return;
        }
        try {
            RuntimeReflection.register(type);
            RuntimeReflection.register(type.getDeclaredConstructors());
            RuntimeReflection.register(type.getDeclaredMethods());
            RuntimeReflection.register(type.getDeclaredFields());
        } catch (LinkageError ignored) {
        }
    }

    /**
     * 为指定接口注册 JDK 动态代理支持。
     *
     * @param interfaceType 代理接口类型
     */
    public void registerProxy(Class<?> interfaceType) {
        if (interfaceType == null) {
            return;
        }
        try {
            RuntimeProxyCreation.register(interfaceType);
        } catch (LinkageError ignored) {
        }
    }

    /**
     * 为指定 Mapper 注册同包同名的 XML 资源。
     * 这样即使 Spring AOT 阶段还没有拿到业务启动类信息，Native Image 构建期也能把 Mapper XML 打进镜像。
     *
     * @param mapperInterface Mapper 接口类型
     */
    public void registerMapperXmlResource(Class<?> mapperInterface) {
        if (mapperInterface == null) {
            return;
        }
        registerResource(mapperInterface.getModule(), mapperInterface.getName().replace('.', '/').concat(".xml"));
    }

    /**
     * 向 Native Image 注册单个资源路径。
     *
     * @param module 资源所在模块
     * @param resourcePath 资源路径
     */
    public void registerResource(Module module, String resourcePath) {
        if (resourcePath == null || resourcePath.isBlank()) {
            return;
        }
        try {
            RuntimeResourceAccess.addResource(module, resourcePath);
        } catch (IllegalArgumentException ignored) {
        } catch (LinkageError ignored) {
        }
    }
}
