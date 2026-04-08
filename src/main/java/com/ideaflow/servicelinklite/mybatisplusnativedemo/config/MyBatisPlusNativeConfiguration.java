package com.ideaflow.servicelinklite.mybatisplusnativedemo.config;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisXMLLanguageDriver;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.mapper.UserMapper;
import org.apache.commons.logging.LogFactory;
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
import org.apache.ibatis.logging.Log;
import org.apache.ibatis.logging.commons.JakartaCommonsLoggingImpl;
import org.apache.ibatis.logging.jdk14.Jdk14LoggingImpl;
import org.apache.ibatis.logging.log4j2.Log4j2Impl;
import org.apache.ibatis.logging.nologging.NoLoggingImpl;
import org.apache.ibatis.logging.slf4j.Slf4jImpl;
import org.apache.ibatis.logging.stdout.StdOutImpl;
import org.apache.ibatis.reflection.TypeParameterResolver;
import org.apache.ibatis.scripting.defaults.RawLanguageDriver;
import org.apache.ibatis.scripting.xmltags.XMLLanguageDriver;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.aot.hint.MemberCategory;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportRuntimeHints;
import org.mybatis.spring.SqlSessionTemplate;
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
     * 显式注册用户 Mapper Bean，
     * 避免 Spring Boot 4 AOT 在 Native 场景下为 MapperScanner 生成的 MapperFactoryBean 构造代码丢失类型参数。
     *
     * @param sqlSessionTemplate MyBatis SqlSessionTemplate
     * @param sqlSessionFactory MyBatis SqlSessionFactory
     * @return 用户 Mapper 代理对象
     */
    @Bean
    UserMapper userMapper(SqlSessionTemplate sqlSessionTemplate, SqlSessionFactory sqlSessionFactory) {
        if (!sqlSessionFactory.getConfiguration().hasMapper(UserMapper.class)) {
            sqlSessionFactory.getConfiguration().addMapper(UserMapper.class);
        }
        return sqlSessionTemplate.getMapper(UserMapper.class);
    }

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
                    SqlSessionFactory.class,
                    MybatisConfiguration.class,
                    PerpetualCache.class,
                    FifoCache.class,
                    LruCache.class,
                    SoftCache.class,
                    WeakCache.class,
                    MybatisSqlSessionFactoryBean.class,
                    ArrayList.class,
                    HashMap.class,
                    TreeSet.class,
                    HashSet.class
            ).forEach(type -> hints.reflection().registerType(type, MemberCategory.values()));

            registerMapperRuntimeHints(UserMapper.class, hints);

            Stream.of(
                    "db/.*\\.sql",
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
            hints.resources().registerPattern(mapperInterfaceType.getName().replace('.', '/').concat(".xml"));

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
