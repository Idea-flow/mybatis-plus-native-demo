package com.baomidou.mybatisplus.core.toolkit;

import com.baomidou.mybatisplus.core.metadata.TableFieldInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.core.toolkit.support.ColumnCache;
import com.baomidou.mybatisplus.core.toolkit.support.IdeaProxyLambdaMeta;
import com.baomidou.mybatisplus.core.toolkit.support.LambdaMeta;
import com.baomidou.mybatisplus.core.toolkit.support.ReflectLambdaMeta;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.core.toolkit.support.SerializedLambda;
import com.baomidou.mybatisplus.core.toolkit.support.ShadowLambdaMeta;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 这是本地覆盖的 MyBatis-Plus Lambda 工具类，
 * 用于把 Lambda 列提取逻辑调整为对 Native Image 更友好的实现，减少对反序列化兜底路径的依赖。
 */
public final class LambdaUtils {

    /**
     * 缓存实体字段与列信息的映射关系。
     */
    private static final Map<String, Map<String, ColumnCache>> COLUMN_CACHE_MAP = new ConcurrentHashMap<>();

    /**
     * 私有构造方法，禁止外部实例化工具类。
     */
    private LambdaUtils() {
    }

    /**
     * 提取 Lambda 元信息。
     * 优先尝试通过 `writeReplace` 直接获取 `java.lang.invoke.SerializedLambda`，
     * 只有在前两种方式都失败时，才退回到 MyBatis-Plus 原有的序列化兜底逻辑。
     *
     * @param func 字段方法引用
     * @param <T> 实体类型
     * @return Lambda 元信息
     */
    public static <T> LambdaMeta extract(SFunction<T, ?> func) {
        if (func instanceof Proxy proxy) {
            return new IdeaProxyLambdaMeta(proxy);
        }
        try {
            return new ReflectLambdaMeta(extractSerializedLambda(func), func.getClass().getClassLoader());
        } catch (Throwable exception) {
            return new ShadowLambdaMeta(SerializedLambda.extract(func));
        }
    }

    /**
     * 统一格式化字段缓存键。
     *
     * @param key 原始字段名
     * @return 大写后的缓存键
     */
    public static String formatKey(String key) {
        return key.toUpperCase(Locale.ENGLISH);
    }

    /**
     * 安装实体字段缓存。
     *
     * @param tableInfo 实体表信息
     */
    public static void installCache(TableInfo tableInfo) {
        COLUMN_CACHE_MAP.put(tableInfo.getEntityType().getName(), createColumnCacheMap(tableInfo));
    }

    /**
     * 获取指定实体的字段缓存映射。
     *
     * @param clazz 实体类型
     * @return 字段缓存映射
     */
    public static Map<String, ColumnCache> getColumnMap(Class<?> clazz) {
        return CollectionUtils.computeIfAbsent(COLUMN_CACHE_MAP, clazz.getName(), key -> {
            TableInfo tableInfo = TableInfoHelper.getTableInfo(clazz);
            return tableInfo == null ? null : createColumnCacheMap(tableInfo);
        });
    }

    /**
     * 创建字段缓存映射。
     *
     * @param info 表信息
     * @return 字段缓存映射
     */
    private static Map<String, ColumnCache> createColumnCacheMap(TableInfo info) {
        Map<String, ColumnCache> map;
        if (info.havePK()) {
            map = CollectionUtils.newHashMapWithExpectedSize(info.getFieldList().size() + 1);
            map.put(formatKey(info.getKeyProperty()), new ColumnCache(info.getKeyColumn(), info.getKeySqlSelect()));
        } else {
            map = CollectionUtils.newHashMapWithExpectedSize(info.getFieldList().size());
        }
        info.getFieldList().forEach(fieldInfo -> putColumnCache(map, fieldInfo));
        return map;
    }

    /**
     * 写入单个字段缓存。
     *
     * @param map 字段缓存容器
     * @param fieldInfo 字段元信息
     */
    private static void putColumnCache(Map<String, ColumnCache> map, TableFieldInfo fieldInfo) {
        map.put(
                formatKey(fieldInfo.getProperty()),
                new ColumnCache(fieldInfo.getColumn(), fieldInfo.getSqlSelect(), fieldInfo.getMapping())
        );
    }

    /**
     * 提取 `java.lang.invoke.SerializedLambda`。
     * 先尝试原有的反射方式，再尝试 MethodHandle 方式，
     * 让 Hidden Class 形式的 Native Lambda 也能拿到 `writeReplace` 返回值。
     *
     * @param func 字段方法引用
     * @param <T> 实体类型
     * @return JDK 序列化 Lambda 元信息
     * @throws Throwable 提取失败时抛出异常，交给上层进入兜底逻辑
     */
    private static <T> java.lang.invoke.SerializedLambda extractSerializedLambda(SFunction<T, ?> func) throws Throwable {
        try {
            Method method = func.getClass().getDeclaredMethod("writeReplace");
            method.setAccessible(true);
            return (java.lang.invoke.SerializedLambda) method.invoke(func);
        } catch (Throwable reflectionException) {
            MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(func.getClass(), MethodHandles.lookup());
            MethodHandle writeReplaceHandle = lookup.findVirtual(
                    func.getClass(),
                    "writeReplace",
                    MethodType.methodType(Object.class)
            );
            return (java.lang.invoke.SerializedLambda) writeReplaceHandle.invoke(func);
        }
    }
}
