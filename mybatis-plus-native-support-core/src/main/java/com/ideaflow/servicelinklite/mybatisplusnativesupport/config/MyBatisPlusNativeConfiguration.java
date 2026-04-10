package com.ideaflow.servicelinklite.mybatisplusnativesupport.config;

import com.baomidou.mybatisplus.annotation.DbType;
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
import com.baomidou.mybatisplus.core.metadata.TableFieldInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.override.MybatisMapperProxy;
import com.baomidou.mybatisplus.core.override.MybatisMapperProxyFactory;
import com.baomidou.mybatisplus.core.toolkit.LambdaUtils;
import com.baomidou.mybatisplus.core.toolkit.MybatisUtils;
import com.baomidou.mybatisplus.core.toolkit.PluginUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.toolkit.support.ColumnCache;
import com.baomidou.mybatisplus.core.toolkit.support.IdeaProxyLambdaMeta;
import com.baomidou.mybatisplus.core.toolkit.support.LambdaMeta;
import com.baomidou.mybatisplus.core.toolkit.support.ReflectLambdaMeta;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.core.toolkit.support.SerializedLambda;
import com.baomidou.mybatisplus.core.toolkit.support.ShadowLambdaMeta;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.pagination.DialectFactory;
import com.baomidou.mybatisplus.extension.plugins.pagination.DialectModel;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.baomidou.mybatisplus.extension.plugins.pagination.dialects.IDialect;
import com.baomidou.mybatisplus.extension.plugins.pagination.dialects.MySqlDialect;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.ideaflow.servicelinklite.mybatisplusnativesupport.aot.MybatisPlusNativeSupportSettings;
import com.ideaflow.servicelinklite.mybatisplusnativesupport.aot.NativeImageClassScanner;
import org.apache.ibatis.annotations.DeleteProvider;
import org.apache.ibatis.annotations.InsertProvider;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.annotations.UpdateProvider;
import org.apache.ibatis.cache.decorators.FifoCache;
import org.apache.ibatis.cache.decorators.LruCache;
import org.apache.ibatis.cache.decorators.SoftCache;
import org.apache.ibatis.cache.decorators.WeakCache;
import org.apache.ibatis.cache.impl.PerpetualCache;
import org.apache.ibatis.javassist.util.proxy.ProxyFactory;
import org.apache.ibatis.javassist.util.proxy.RuntimeSupport;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.executor.parameter.ParameterHandler;
import org.apache.ibatis.executor.resultset.ResultSetHandler;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.logging.Log;
import org.apache.ibatis.logging.commons.JakartaCommonsLoggingImpl;
import org.apache.ibatis.logging.jdk14.Jdk14LoggingImpl;
import org.apache.ibatis.logging.log4j2.Log4j2Impl;
import org.apache.ibatis.logging.nologging.NoLoggingImpl;
import org.apache.ibatis.logging.slf4j.Slf4jImpl;
import org.apache.ibatis.logging.stdout.StdOutImpl;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.ParameterMapping;
import org.apache.ibatis.reflection.TypeParameterResolver;
import org.apache.ibatis.reflection.DefaultReflectorFactory;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.scripting.defaults.RawLanguageDriver;
import org.apache.ibatis.scripting.xmltags.XMLLanguageDriver;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.aot.hint.MemberCategory;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.aot.hint.TypeReference;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportRuntimeHints;
import org.springframework.util.ReflectionUtils;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 这是 MyBatis-Plus 的 Native Image 配置类，
 * 用于在 GraalVM AOT 编译阶段补齐 MyBatis-Plus 运行时需要的反射、代理和资源提示。
 */
@Configuration(proxyBeanMethods = false)
@ImportRuntimeHints(MyBatisPlusNativeConfiguration.MyBatisRuntimeHintsRegistrar.class)
public class MyBatisPlusNativeConfiguration {

    /**
     * 这是运行时提示注册器，
     * 用于注册 MyBatis-Plus 在 Native Image 运行阶段需要访问的反射类和资源文件。
     */
    static class MyBatisRuntimeHintsRegistrar implements RuntimeHintsRegistrar {

        /**
         * 注册 MyBatis 与 MyBatis-Plus 需要的基础反射类型和资源。
         *
         * @param hints 运行时提示对象
         * @param classLoader 类加载器
         */
        @Override
        public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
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
                    Executor.class,
                    ParameterHandler.class,
                    ResultSetHandler.class,
                    StatementHandler.class,
                    SqlSessionFactory.class,
                    MybatisConfiguration.class,
                    PerpetualCache.class,
                    FifoCache.class,
                    LruCache.class,
                    SoftCache.class,
                    WeakCache.class,
                    MybatisSqlSessionFactoryBean.class,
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
                    TableInfo.class,
                    TableFieldInfo.class,
                    LambdaUtils.class,
                    MybatisUtils.class,
                    LambdaMeta.class,
                    ReflectLambdaMeta.class,
                    ShadowLambdaMeta.class,
                    IdeaProxyLambdaMeta.class,
                    SerializedLambda.class,
                    ColumnCache.class,
                    SFunction.class,
                    MapperProxyMetadata.class,
                    MybatisMapperProxy.class,
                    MybatisMapperProxyFactory.class,
                    PluginUtils.class,
                    PluginUtils.MPBoundSql.class,
                    PluginUtils.MPStatementHandler.class,
                    IPage.class,
                    Page.class,
                    PageDTO.class,
                    OrderItem.class,
                    MybatisPlusInterceptor.class,
                    InnerInterceptor.class,
                    PaginationInnerInterceptor.class,
                    DialectFactory.class,
                    DialectModel.class,
                    IDialect.class,
                    MySqlDialect.class,
                    DbType.class,
                    BoundSql.class,
                    ParameterMapping.class,
                    MetaObject.class,
                    DefaultReflectorFactory.class,
                    ArrayList.class,
                    HashMap.class,
                    TreeSet.class,
                    HashSet.class
            ).forEach(type -> hints.reflection().registerType(type, MemberCategory.values()));

            hints.reflection().registerType(
                    TypeReference.of("com.baomidou.mybatisplus.core.toolkit.Wrappers$EmptyWrapper"),
                    MemberCategory.values()
            );

            registerMyBatisPluginProxyHints(hints);
            registerLambdaSerializationHints(hints);
            registerMyBatisResourceHints(hints);
            MybatisPlusNativeSupportSettings settings = resolveSettings(classLoader);
            if (settings == null) {
                return;
            }

            NativeImageClassScanner scanner = new NativeImageClassScanner(classLoader);
            for (Class<?> mapperInterface : settings.resolveMapperInterfaces(scanner)) {
                registerMapperRuntimeHints(mapperInterface, hints);
            }
        }

        /**
         * 解析当前 Native 支持配置。
         * 常规 JVM 启动和测试阶段没有 Native 构建参数时会返回 `null`，
         * 从而避免日常运行被构建期配置强绑定。
         *
         * @param classLoader 当前类加载器
         * @return Native 支持配置，解析失败时返回 `null`
         */
        private MybatisPlusNativeSupportSettings resolveSettings(ClassLoader classLoader) {
            String applicationClassName =
                    System.getProperty(MybatisPlusNativeSupportSettings.APPLICATION_CLASS_PROPERTY);
            if (applicationClassName == null || applicationClassName.isBlank()) {
                return null;
            }
            return MybatisPlusNativeSupportSettings.fromSystemProperty(classLoader);
        }

        /**
         * 注册 MyBatis 插件链会创建的 JDK 动态代理提示，
         * 避免 Native 模式下分页与 Wrapper 查询在创建代理时缺少代理元数据。
         *
         * @param hints 运行时提示对象
         */
        private void registerMyBatisPluginProxyHints(RuntimeHints hints) {
            Stream.of(
                    Executor.class,
                    ParameterHandler.class,
                    ResultSetHandler.class,
                    StatementHandler.class,
                    SFunction.class
            ).forEach(hints.proxies()::registerJdkProxy);
        }

        /**
         * 注册 Lambda 条件构造器依赖的序列化提示，
         * 避免 Native 模式下方法引用在提取列名时因 SerializedLambda 不可反序列化而失败。
         *
         * @param hints 运行时提示对象
         */
        private void registerLambdaSerializationHints(RuntimeHints hints) {
            hints.reflection().registerJavaSerialization(java.lang.invoke.SerializedLambda.class);
            hints.reflection().registerJavaSerialization(SerializedLambda.class);
            hints.reflection().registerType(java.lang.invoke.SerializedLambda.class, MemberCategory.values());
        }

        /**
         * 注册 MyBatis XML 解析过程需要的通用资源提示。
         * 这里不依赖业务启动类配置，避免 Spring AOT 阶段因为还拿不到自定义系统属性而漏掉 XML Mapper 资源。
         *
         * @param hints 运行时提示对象
         */
        private void registerMyBatisResourceHints(RuntimeHints hints) {
            Stream.of(
                    "db/.*\\.sql",
                    "mybatis/**/*.xml",
                    "mapper/**/*.xml",
                    "mappers/**/*.xml",
                    "org/apache/ibatis/builder/xml/.*.dtd",
                    "org/apache/ibatis/builder/xml/.*.xsd"
            ).forEach(hints.resources()::registerPattern);
        }

        /**
         * 为指定 Mapper 注册 Native 运行时提示，
         * 包括 JDK 动态代理、XML 资源以及方法相关的参数和返回值类型。
         *
         * @param mapperInterfaceType Mapper 接口类型
         * @param hints 运行时提示对象
         */
        private void registerMapperRuntimeHints(Class<?> mapperInterfaceType, RuntimeHints hints) {
            registerReflectionTypeIfNecessary(mapperInterfaceType, hints);
            hints.proxies().registerJdkProxy(mapperInterfaceType);
            String mapperResourcePath = mapperInterfaceType.getName().replace('.', '/').concat(".xml");
            String mapperPackagePath = mapperInterfaceType.getPackageName().replace('.', '/');
            hints.resources().registerPattern(mapperResourcePath);
            hints.resources().registerPattern(mapperPackagePath.concat("/*.xml"));

            Method[] methods = ReflectionUtils.getAllDeclaredMethods(mapperInterfaceType);
            for (Method method : methods) {
                if (method.getDeclaringClass() == Object.class) {
                    continue;
                }
                ReflectionUtils.makeAccessible(method);
                registerSqlProviderTypes(method, hints, SelectProvider.class, SelectProvider::value, SelectProvider::type);
                registerSqlProviderTypes(method, hints, InsertProvider.class, InsertProvider::value, InsertProvider::type);
                registerSqlProviderTypes(method, hints, UpdateProvider.class, UpdateProvider::value, UpdateProvider::type);
                registerSqlProviderTypes(method, hints, DeleteProvider.class, DeleteProvider::value, DeleteProvider::type);

                Class<?> returnType = MyBatisMapperTypeUtils.resolveReturnClass(mapperInterfaceType, method);
                registerReflectionTypeIfNecessary(returnType, hints);

                MyBatisMapperTypeUtils.resolveParameterClasses(mapperInterfaceType, method)
                        .forEach(parameterType -> registerReflectionTypeIfNecessary(parameterType, hints));
            }
        }

        /**
         * 注册 Mapper 方法上 Provider 注解声明的类型，
         * 避免 Native 模式下因动态解析 SQL Provider 而缺少反射信息。
         *
         * @param method Mapper 方法
         * @param hints 运行时提示对象
         * @param annotationType Provider 注解类型
         * @param providerTypeResolvers Provider 类型解析函数
         * @param <T> Provider 注解泛型
         */
        @SafeVarargs
        private final <T extends Annotation> void registerSqlProviderTypes(
                Method method,
                RuntimeHints hints,
                Class<T> annotationType,
                Function<T, Class<?>>... providerTypeResolvers) {
            for (T annotation : method.getAnnotationsByType(annotationType)) {
                for (Function<T, Class<?>> providerTypeResolver : providerTypeResolvers) {
                    registerReflectionTypeIfNecessary(providerTypeResolver.apply(annotation), hints);
                }
            }
        }

        /**
         * 按需注册反射类型，
         * 只处理当前业务和框架类型，跳过基础 Java 原生类型。
         *
         * @param type 需要注册的类型
         * @param hints 运行时提示对象
         */
        private void registerReflectionTypeIfNecessary(Class<?> type, RuntimeHints hints) {
            if (type == null || type.isPrimitive() || type.getName().startsWith("java")) {
                return;
            }
            hints.reflection().registerType(type, MemberCategory.values());
        }
    }

    /**
     * 这是 Mapper 泛型解析工具类，
     * 用于在 AOT 阶段解析 Mapper 方法的真实返回类型和参数类型。
     */
    static class MyBatisMapperTypeUtils {

        /**
         * 私有构造方法，禁止外部实例化工具类。
         */
        private MyBatisMapperTypeUtils() {
        }

        /**
         * 解析 Mapper 方法的真实返回类型。
         *
         * @param mapperInterface Mapper 接口类型
         * @param method Mapper 方法
         * @return 解析后的返回类型
         */
        static Class<?> resolveReturnClass(Class<?> mapperInterface, Method method) {
            Type resolvedReturnType = TypeParameterResolver.resolveReturnType(method, mapperInterface);
            return typeToClass(resolvedReturnType, method.getReturnType());
        }

        /**
         * 解析 Mapper 方法的真实参数类型集合。
         *
         * @param mapperInterface Mapper 接口类型
         * @param method Mapper 方法
         * @return 参数类型集合
         */
        static Set<Class<?>> resolveParameterClasses(Class<?> mapperInterface, Method method) {
            return Stream.of(TypeParameterResolver.resolveParamTypes(method, mapperInterface))
                    .map(type -> typeToClass(type, type instanceof Class<?> clazz ? clazz : Object.class))
                    .collect(Collectors.toSet());
        }

        /**
         * 把 Type 解析成 Class，
         * 兼容普通类型、泛型参数、数组和 Map 结构。
         *
         * @param source 待转换的 Type
         * @param fallback 兜底类型
         * @return 转换后的 Class
         */
        private static Class<?> typeToClass(Type source, Class<?> fallback) {
            Class<?> result = null;
            if (source instanceof Class<?> clazz) {
                result = clazz.isArray() ? clazz.getComponentType() : clazz;
            } else if (source instanceof ParameterizedType parameterizedType) {
                int index = (parameterizedType.getRawType() instanceof Class<?> rawType
                        && Map.class.isAssignableFrom(rawType)
                        && parameterizedType.getActualTypeArguments().length > 1) ? 1 : 0;
                Type actualType = parameterizedType.getActualTypeArguments()[index];
                result = typeToClass(actualType, fallback);
            }
            return result == null ? fallback : result;
        }
    }
}
