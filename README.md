# MyBatis-Plus Native Support Demo

这是一个已经整理成“可复用模块 + 演示应用”结构的示例工程，用来把 MyBatis-Plus 在 GraalVM Native Image 下常见的反射、代理、Lambda 与 Mapper 注册问题收敛成一套可迁移方案。

## 模块结构

当前工程拆成了三个 Maven 模块：

1. `mybatis-plus-native-support-core`
   放通用 Native 支持逻辑：
   - `aot/**`
   - `config/**`
   - Native Feature 入口
   - Mapper 自动扫描注册
   - RuntimeHints 注册

2. `mybatis-plus-native-support-lambda-override`
   只放覆盖类：
   - `com/baomidou/mybatisplus/core/toolkit/LambdaUtils.java`

3. `mybatis-plus-native-demo-app`
   放演示业务代码：
   - 启动类
   - Controller / Service / Mapper / Entity
   - 业务配置
   - `application.yml`
   - 测试代码

## 当前复用方式

如果你要把这套能力迁到别的 `Spring Boot + MyBatis-Plus` 项目，推荐直接复用这两个模块：

1. 业务项目依赖：
   - `mybatis-plus-native-support-core`
   - `mybatis-plus-native-support-lambda-override`

2. 启动类加注解：

```java
@SpringBootApplication
@EnableMybatisPlusNativeSupport(scanPackages = {"xxx.entity", "xxx.mapper"})
public class DemoApplication {
}
```

3. 业务项目 `native-maven-plugin` 保留这些构建参数：

```xml
<buildArgs>
    <buildArg>--features=com.ideaflow.servicelinklite.mybatisplusnativesupport.aot.MybatisPlusNativeRuntimeFeature</buildArg>
    <buildArg>-Dmybatis-plus.native.applicationClass=${main.class}</buildArg>
    <buildArg>--no-fallback</buildArg>
    <buildArg>-Dfile.encoding=UTF-8</buildArg>
</buildArgs>
```

## 这次模块化后的关键变化

和之前单模块版本相比，现在有这些变化：

1. 去掉了项目专属的 `MybatisPlusNativeProjectDefinition`。
   Native 支持不再依赖手工维护“启动类 + Mapper 列表”。

2. 改成“启动类注解 + 扫描包 + BaseMapper 自动发现”。
   这样迁移到新项目时，只需要加依赖、加注解、补扫描包。

3. Native Feature 通过构建参数接收启动类。
   业务项目不需要再复制一份项目定义类。

4. `LambdaUtils` 覆盖类单独下沉成独立模块。
   以后迁移时不会再把 `com.baomidou...LambdaUtils` 混在业务模块里。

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

我已经在当前工程实际完成了下面两项验证：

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

如果下一步你想把它继续做成更像 starter 的形态，最值得继续推进的是：

1. 把 `support-core` 里的配置进一步收敛成自动配置入口。
2. 给新项目补一份最小接入示例。
3. 再补一轮“多包实体 / 多模块 Mapper / XML Mapper”场景验证。
