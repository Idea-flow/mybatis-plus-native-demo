package com.ideaflow.servicelinklite.mybatisplusnativesupport.aot;

import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * 这是 Native Image 构建期使用的类扫描器，
 * 用于在 GraalVM 分析阶段收集应用类和 MyBatis-Plus 相关类，给 Feature 做统一注册。
 */
public class NativeImageClassScanner {

    /**
     * 当前扫描器使用的类加载器。
     */
    private final ClassLoader classLoader;

    /**
     * 使用指定类加载器创建扫描器实例。
     *
     * @param classLoader Native Image 构建期的应用类加载器
     */
    public NativeImageClassScanner(ClassLoader classLoader) {
        this.classLoader = classLoader;
    }

    /**
     * 扫描指定包及其子包下的所有可加载类。
     *
     * @param basePackage 基础包名
     * @return 可成功加载的类集合
     */
    public Set<Class<?>> collectClasses(String basePackage) {
        return collectClasses(basePackage, clazz -> true);
    }

    /**
     * 扫描指定包及其子包下满足条件的可加载类。
     *
     * @param basePackage 基础包名
     * @param predicate 类过滤条件
     * @return 满足条件的类集合
     */
    public Set<Class<?>> collectClasses(String basePackage, Predicate<Class<?>> predicate) {
        Set<Class<?>> classes = new HashSet<>();
        try {
            for (String className : findClassNames(basePackage)) {
                if (className.contains("__")) {
                    continue;
                }
                Class<?> clazz = loadClass(className);
                if (clazz != null && predicate.test(clazz)) {
                    classes.add(clazz);
                }
            }
        } catch (IOException ignored) {
            return classes;
        }
        return classes;
    }

    /**
     * 判断一个应用类是否具备 Lambda 反序列化入口。
     * 只要类中包含编译器生成的 `$deserializeLambda$` 方法，就可以作为 Lambda capturing class 注册。
     *
     * @param clazz 待判断的类
     * @return 是否包含 Lambda 反序列化入口
     */
    public boolean isLambdaCapturingClass(Class<?> clazz) {
        for (var method : clazz.getDeclaredMethods()) {
            if (method.getName().contains("$deserializeLambda$")) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断类是否是 Spring Boot 启动类或普通 Java 启动类。
     *
     * @param clazz 待判断的类
     * @return 是否为应用入口类
     */
    public boolean isApplicationEntryClass(Class<?> clazz) {
        if (clazz.isAnnotationPresent(SpringBootApplication.class)) {
            return true;
        }
        for (var method : clazz.getDeclaredMethods()) {
            if ("main".equals(method.getName())
                    && void.class.equals(method.getReturnType())
                    && java.lang.reflect.Modifier.isStatic(method.getModifiers())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 使用当前类加载器尝试加载指定类。
     *
     * @param className 全限定类名
     * @return 成功时返回 Class，失败时返回 null
     */
    public Class<?> loadClass(String className) {
        try {
            return classLoader.loadClass(className);
        } catch (ClassNotFoundException | LinkageError ignored) {
            return null;
        }
    }

    /**
     * 查找指定包下的全部类名。
     *
     * @param basePackage 基础包名
     * @return 类名集合
     * @throws IOException 资源扫描异常
     */
    private Set<String> findClassNames(String basePackage) throws IOException {
        Set<String> classNames = new HashSet<>();
        String path = basePackage.replace('.', '/');
        Enumeration<URL> resources = classLoader.getResources(path);
        while (resources.hasMoreElements()) {
            URL resource = resources.nextElement();
            String protocol = resource.getProtocol();
            if ("file".equals(protocol)) {
                File directory = new File(URLDecoder.decode(resource.getFile(), StandardCharsets.UTF_8));
                if (directory.exists()) {
                    findClassesInDirectory(directory, basePackage, classNames);
                }
                continue;
            }
            if (!"jar".equals(protocol)) {
                continue;
            }
            String jarPath = resource.getFile().substring(5, resource.getFile().indexOf('!'));
            try (JarFile jarFile = new JarFile(URLDecoder.decode(jarPath, StandardCharsets.UTF_8))) {
                Enumeration<JarEntry> entries = jarFile.entries();
                while (entries.hasMoreElements()) {
                    JarEntry entry = entries.nextElement();
                    String entryName = entry.getName();
                    if (entry.isDirectory() || !entryName.endsWith(".class")) {
                        continue;
                    }
                    if (!entryName.startsWith(path)) {
                        continue;
                    }
                    classNames.add(entryName.substring(0, entryName.length() - 6).replace('/', '.'));
                }
            }
        }
        return classNames;
    }

    /**
     * 递归扫描目录中的类文件并转换为全限定类名。
     *
     * @param directory 当前目录
     * @param packageName 当前包名
     * @param classNames 类名收集容器
     */
    private void findClassesInDirectory(File directory, String packageName, Set<String> classNames) {
        File[] files = directory.listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            if (file.isDirectory()) {
                String nextPackageName = packageName.isEmpty()
                        ? file.getName()
                        : packageName + "." + file.getName();
                findClassesInDirectory(file, nextPackageName, classNames);
                continue;
            }
            if (!file.getName().endsWith(".class")) {
                continue;
            }
            String simpleClassName = file.getName().substring(0, file.getName().length() - 6);
            classNames.add(packageName.isEmpty() ? simpleClassName : packageName + "." + simpleClassName);
        }
    }
}
