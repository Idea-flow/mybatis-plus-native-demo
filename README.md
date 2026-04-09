# MyBatis-Plus Native Support Demo

这是一个已经整理成“本地 starter + 底层支持模块 + 演示应用”结构的示例工程，用来把 MyBatis-Plus 在 GraalVM Native Image 下常见的反射、代理、Lambda 与 Mapper 注册问题收敛成一套可直接复用的 Maven 依赖方案。

## 模块结构

当前工程拆成了四个 Maven 模块：

1. `mybatis-plus-native-support-core`
   放底层通用能力：
   - `aot/**`
   - `config/**`
   - Native Feature 入口
   - RuntimeHints 注册
   - Mapper 自动扫描基础逻辑

2. `mybatis-plus-native-support-lambda-override`
   只放覆盖类：
   - `com/baomidou/mybatisplus/core/toolkit/LambdaUtils.java`

3. `mybatis-plus-native-support-spring-boot-starter`
   放 Starter 自动装配壳子：
   - `AutoConfiguration`
   - `ConfigurationProperties`
   - 自动导入 Native 配置
   - 自动注册 Mapper BeanDefinition 后处理器

4. `mybatis-plus-native-demo-app`
   放演示业务代码：
   - 启动类
   - Controller / Service / Mapper / Entity
   - 业务配置
   - `application.yml`
   - 测试代码

## 推荐接入方式

如果你要在其他项目里直接复用，优先引入 starter：

```xml
<dependency>
    <groupId>com.ideaflow.servicelinklite</groupId>
    <artifactId>mybatis-plus-native-support-spring-boot-starter</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

Java 代码层面默认不再要求业务启动类手写 `@EnableMybatisPlusNativeSupport`。
只要你的 Mapper、实体、Service 基本都在 Spring Boot 主包下面，starter 会自动接管：

1. MyBatis-Plus Native RuntimeHints
2. Mapper BeanDefinition 自动注册
3. `LambdaUtils` Native 兼容覆盖

## 可选扩展配置

如果业务项目存在主包之外的共享实体或共享 Mapper，可以补充配置：

```yaml
mybatis-plus:
  native:
    enabled: true
    scan-packages:
      - com.example.shared.entity
      - com.example.shared.mapper
```

上面这个配置主要影响 JVM 运行阶段的自动注册。

如果你还要做 Native 打包，并且这些额外包不在启动类主包下，建议再把同名 Maven 属性传给 `native-maven-plugin`：

```xml
<properties>
    <mybatis-plus.native.scan-packages>com.example.shared.entity,com.example.shared.mapper</mybatis-plus.native.scan-packages>
</properties>
```

## 业务项目仍需保留的 Native 构建参数

Starter 能解决 Java 接入和自动装配，但 Maven 插件参数仍然需要业务项目自己保留：

```xml
<buildArgs>
    <buildArg>--features=com.ideaflow.servicelinklite.mybatisplusnativesupport.aot.MybatisPlusNativeRuntimeFeature</buildArg>
    <buildArg>-Dmybatis-plus.native.applicationClass=${main.class}</buildArg>
    <buildArg>-Dmybatis-plus.native.scan-packages=${mybatis-plus.native.scan-packages}</buildArg>
    <buildArg>--no-fallback</buildArg>
    <buildArg>-Dfile.encoding=UTF-8</buildArg>
</buildArgs>
```

这是 Maven/Native 插件层面的限制，不是 starter 单独一个依赖就能替业务项目注入进去的。

## 当前 demo 的接入方式

当前演示应用已经切成“只依赖 starter”的形态：

- [mybatis-plus-native-demo-app/pom.xml](/Users/wangpenglong/projects/java/mybatis-plus-native-demo/mybatis-plus-native-demo-app/pom.xml)

它不再分别显式依赖 `core` 与 `lambda-override`，启动类也不再显式写 `@EnableMybatisPlusNativeSupport`。

## 底层模块方式

如果你后面要做更细粒度定制，也可以直接依赖底层模块：

1. `mybatis-plus-native-support-core`
2. `mybatis-plus-native-support-lambda-override`

这时你可以继续在启动类上显式使用：

```java
@SpringBootApplication
@EnableMybatisPlusNativeSupport(scanPackages = {"xxx.entity", "xxx.mapper"})
public class DemoApplication {
}
```

## 这次 starter 化后的关键变化

和之前“模块化但还不算 starter”的版本相比，现在有这些变化：

1. 新增了 `mybatis-plus-native-support-spring-boot-starter` 模块。
2. 业务应用默认只需要依赖 starter。
3. Mapper 注册改成了 Spring Boot 自动装配驱动，不再依赖启动类显式启用注解。
4. Native Feature 仍然保持独立，业务项目只需要保留构建参数即可。
5. `LambdaUtils` 覆盖类继续下沉在独立模块里，由 starter 统一带入。

## 本地验证命令

在当前多模块工程根目录执行：

```bash
./mvnw -q -DskipTests compile
./mvnw -Pnative -q -pl mybatis-plus-native-demo-app -am -DskipTests package
```

Native 产物位置：

```bash
./mybatis-plus-native-demo-app/target/mybatis-plus-native-demo-app
```

## 本次实际验证结果

我已经在当前 starter 结构下实际完成了下面两项验证：

1. `./mvnw -q -DskipTests compile`
   结果：通过。

2. `./mvnw -Pnative -q -pl mybatis-plus-native-demo-app -am -DskipTests package`
   结果：通过，成功生成 Native 可执行文件。

## 环境要求

如果你要在本地继续验证演示应用运行，需要准备：

1. GraalVM JDK，并确保 `native-image` 可用。
2. 可访问的 MySQL 数据库。
3. 业务配置中对应的端口和数据库账号密码。

## 后续建议

如果下一步你还想把它进一步做成“更像正式 starter”的状态，最值得继续推进的是：

1. 提供单独的示例消费项目，专门演示只依赖 starter 的接入方式。
2. 把 Native 插件配置整理成可复制的 Maven profile 模板。
3. 再补一轮“多包实体 / 多模块 Mapper / XML Mapper”场景验证。
