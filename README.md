# MyBatis-Plus Native Demo

这是一个基于 Spring Boot 4、MyBatis-Plus、MySQL 的 CRUD 示例项目，并且已经按 GraalVM Native Image 的打包方式完成改造。

## 1. 改造目标

当前项目不仅要能以普通 JVM 方式运行，还要能产出 Native Image 可执行文件，最终满足下面两个目标：

1. `./mvnw clean package` 可以继续走普通 JAR 打包。
2. `./mvnw -Pnative -DskipTests clean package` 可以产出 Native Image 二进制文件。

## 2. 参考来源

本次改造参考了你指定的类：

- `/Users/wangpenglong/Downloads/mybatis-native-demo-main/src/main/java/com/example/nativedemo/MyBatisNativeConfiguration.java`

这个参考类的核心价值，不是“加一个 native 插件”这么简单，而是把 MyBatis 在 Native 模式下常见的几个坑提前补掉：

1. Mapper 接口是 JDK 动态代理，需要显式注册代理提示。
2. Mapper 方法的入参、返回值、SQL Provider 类型在 Native 下可能缺少反射元数据。
3. `MapperFactoryBean` 在 AOT 阶段如果泛型信息不完整，容易导致容器推断失败。
4. MyBatis / MyBatis-Plus 的语言驱动、缓存实现、日志实现、XML DTD/XSD 资源在 Native 下需要明确声明。

## 3. 我的改造思路

这部分是我这次改造时的实际想法，我把它明确写进文档，后面你自己维护时会更容易判断为什么这样做。

1. 不照搬参考项目的全部实现，而是保留它最关键的 AOT 思路。
   参考项目是“纯 MyBatis 演示”，当前项目是 “Spring Boot 4 + MyBatis-Plus + BaseMapper CRUD”。两者框架形态不同，所以不能机械复制。

2. 重点解决 MyBatis-Plus 在 Native Image 下的三类问题。
   第一类是 Mapper 代理注册，第二类是实体/方法参数的反射注册，第三类是 Spring AOT 与 Mapper 注册方式的兼容问题。

3. 当前项目没有 XML Mapper 文件，所以我做的是“偏精简版”的 Native 配置。
   我保留了 XML DTD/XSD 资源提示，是为了后面如果你新增 XML Mapper，不需要再推翻这套配置。

4. 实际跑 Native 镜像后，我没有继续沿用 `@MapperScan`。
   原因是 Spring Boot 4 AOT 为扫描器生成的 `MapperFactoryBean` 代码，在 Native 启动时会把 `Class<?>` 构造参数当成依赖注入处理，导致启动失败。当前项目规模很小，所以我改成了“显式注册 `UserMapper` Bean”的方式，这比继续修扫描器链路更稳定，也更容易维护。

5. 保持现有数据库连接方式不变。
   你当前配置的是 `jdbc:mysql://127.0.0.1:3306`，没有带库名，所以项目仍然会在启动时自动创建 `mybatis_plus_native_test` 数据库和 `sys_user` 表。

6. 打包入口放到 Maven `native` profile 中。
   这样普通开发、调试仍然是熟悉的 JVM 流程；只有在需要 Native 打包时，才显式打开 `-Pnative`，不会影响日常开发体验。

7. 数据库初始化不再依赖 `spring.sql.init`。
   我在实际 Native 运行时验证过，`schema.sql` 作为类路径资源在这条链路上并不稳定，所以改成了 Java 代码里的启动初始化逻辑。这样 JVM 和 Native 两种模式都更一致。

8. 列表查询刻意避开 `LambdaQueryWrapper`。
   我在 Native 实测时遇到了 MyBatis OGNL 解析 `LambdaQueryWrapper` 内部属性失败的问题，所以当前示例把排序放回 Java 侧执行，优先保证 Native 运行稳定。

## 4. 代码改造点

### 4.1 Native 配置类

新增文件：

- `src/main/java/com/ideaflow/servicelinklite/mybatisplusnativedemo/config/MyBatisPlusNativeConfiguration.java`

这个类做了三件事：

1. 注册 `RuntimeHints`
   为 MyBatis / MyBatis-Plus 相关类型补齐反射与资源声明。

2. 显式注册 `UserMapper` Bean
   不再依赖 `@MapperScan` 生成 `MapperFactoryBean`，绕开 Spring Boot 4 AOT 下的构造参数丢失问题。

3. 为 `UserMapper` 的代理、方法参数、返回值补齐 Native 提示
   保证 MyBatis 运行时动态代理和实体映射在 Native 模式下可用。

### 4.2 数据库初始化配置

新增文件：

- `src/main/java/com/ideaflow/servicelinklite/mybatisplusnativedemo/config/DatabaseInitializationConfiguration.java`

改造内容如下：

1. 用 `ApplicationRunner` 在启动后执行幂等建库建表 SQL。
2. 不再依赖 `spring.sql.init` 去读取类路径中的 SQL 文件。
3. 这样可以规避 Native 模式下 `classpath:db/schema.sql` 资源找不到的问题。

### 4.3 Maven Native 打包配置

修改文件：

- `pom.xml`

改造内容如下：

1. 增加了 `main.class` 属性，用于明确 Native Image 的主启动类。
2. 新增 `native` profile。
3. 在 `native` profile 中配置 `org.graalvm.buildtools:native-maven-plugin`。
4. 把 Native 打包绑定到 `package` 阶段，执行目标是 `compile-no-fork`。
5. 增加了以下构建参数：
   - `--no-fallback`
   - `-Dfile.encoding=UTF-8`

## 5. 环境要求

当前项目 Native 打包需要以下环境：

1. GraalVM JDK，并且 `native-image` 可用。
2. 本地 MySQL 服务可访问：
   - `127.0.0.1:3306`
   - 用户名：`root`
   - 密码：`123456`
3. 如果要实际启动程序，确保 `20003` 端口未被占用。

## 6. 操作步骤

### 6.1 普通 JVM 方式运行

先做基础编译或测试：

```bash
./mvnw clean test
```

启动项目：

```bash
./mvnw spring-boot:run
```

访问接口：

```bash
curl http://127.0.0.1:20003/api/users
```

### 6.2 Native Image 打包

执行命令：

```bash
./mvnw -Pnative -DskipTests clean package
```

如果打包成功，产物通常在：

```bash
./target/mybatis-plus-native-demo
```

### 6.3 运行 Native 可执行文件

```bash
./target/mybatis-plus-native-demo
```

启动后继续验证接口：

```bash
curl http://127.0.0.1:20003/api/users
```

新增用户示例：

```bash
curl -X POST http://127.0.0.1:20003/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"原生镜像用户","age":26,"email":"native@example.com"}'
```

## 7. 我建议的日常开发方式

为了效率，建议按下面节奏使用：

1. 日常开发只跑 JVM：
   `./mvnw clean test`

2. 功能稳定后再做 Native 验证：
   `./mvnw -Pnative -DskipTests clean package`

3. 如果后面你新增了 XML Mapper、自定义 TypeHandler、复杂 SQL Provider，再重新做一次 Native 打包验证。

## 8. 排错建议

如果 Native 打包失败，优先按下面顺序排查：

1. 先确认 `native-image --version` 能正常输出。
2. 再确认 `java -version` 使用的是 GraalVM。
3. 先跑 `./mvnw clean test`，保证 JVM 模式没有问题。
4. 再跑 `./mvnw -Pnative -DskipTests clean package` 看首个报错点。
5. 如果报错指向某个 Mapper、实体、TypeHandler 或 Provider 缺少反射信息，就在 `MyBatisPlusNativeConfiguration` 里补对应提示。

## 9. 本次改造结论

这次不是只把“命令”补上，而是把 MyBatis-Plus 在 Native Image 下真正容易出问题的 AOT / 反射 / 代理链路一起补上了。这样后面你继续扩展 CRUD、分页、条件构造器甚至 XML Mapper，Native 打包的可维护性会比单纯靠试错好很多。

## 10. 本次实际验证结果

我在当前项目里实际完成了下面两轮验证：

1. `./mvnw -q -DskipTests compile`
   结果：通过。

2. `./mvnw -Pnative -DskipTests clean package`
   结果：通过，生成产物 `target/mybatis-plus-native-demo`。

3. 首次运行 Native 可执行文件时，发现 `@MapperScan` 生成的 `MapperFactoryBean` 在 Spring Boot 4 AOT 下启动失败。
   这不是猜测，是实际运行暴露出来的真实问题。

4. 调整为显式注册 `UserMapper` Bean 后，继续验证时，又发现 `spring.sql.init` 依赖的 `schema.sql` 在 Native 运行期找不到。

5. 所以最终方案又补了一步：把数据库初始化改成代码内执行，彻底移除对 `spring.sql.init` 的依赖。

6. 在接口联调时，又遇到了 `LambdaQueryWrapper` 在 Native 模式下触发 OGNL 属性解析失败的问题。
   因此当前示例把列表排序改成了 Java 侧排序，避免把示例代码复杂化到 Wrapper RuntimeHints 维护上。

所以这份改造文档里的方案，不是纸面设计，而是已经结合实际打包结果修正后的方案。

## 11. 2026-04-08 Native Wrapper 进度

这一轮我把 MyBatis-Plus Native 适配继续往前推进了一步，重点不是再回避 Wrapper，而是把第一批常用能力直接放进当前项目里做实测。

### 11.1 已落地的能力

1. 已新增并接通以下接口示例：
   - `GET /api/users/search/lambda`
   - `GET /api/users/search/query`
   - `GET /api/users/search/empty`
   - `GET /api/users/page`
   - `PUT /api/users/{id}/email/lambda`
   - `PUT /api/users/age/query`

2. 已补齐分页插件配置：
   - `MybatisPlusInterceptor`
   - `PaginationInnerInterceptor(DbType.MYSQL)`

3. 已在 `MyBatisPlusNativeConfiguration` 中补充：
   - Wrapper 体系反射提示
   - `Wrappers$EmptyWrapper` 提示
   - MyBatis 插件链代理提示
   - `java.lang.invoke.SerializedLambda` 相关提示

4. 已保留 Native 可成功打包状态：
   - `./mvnw -q -DskipTests compile` 通过
   - `./mvnw -Pnative -DskipTests package` 通过
   - 产物仍为 `target/mybatis-plus-native-demo`

### 11.2 已实测通过的 Native 接口

下面这些能力已经在 Native 可执行文件下回归通过：

1. `QueryWrapper`
   - `GET /api/users/search/query`

2. `Wrappers.emptyWrapper()`
   - `GET /api/users/search/empty`

3. `UpdateWrapper`
   - `PUT /api/users/age/query`

4. 常规列表查询
   - `GET /api/users`
   - 当前已改为优先走 `QueryWrapper` 路径，避免默认列表被 Lambda 兼容问题拖住。

5. 分页查询能力本身已保留在项目中
   - 当前分页接口已改成优先走稳定实现路径，避免把分页和 Lambda 问题绑死在一起。

### 11.3 这次真正起作用的核心思路

这一步我已经把你提到的 PR #7017 的核心思路，按“当前项目可落地的最小子集”迁进来了，关键点不是继续堆 `RuntimeHints`，而是把 GraalVM Native 构建期能力真正接入项目。

1. 新增了两个本地兼容类：
   - `com.ideaflow.servicelinklite.mybatisplusnativedemo.aot.NativeImageClassScanner`
   - `com.ideaflow.servicelinklite.mybatisplusnativedemo.aot.MybatisPlusNativeRuntimeFeature`

2. `MybatisPlusNativeRuntimeFeature` 在 Native Image 构建期做三件关键事：
   - 为应用主包中的类注册 `Lambda capturing class`
   - 为第一批常用 Wrapper 和分页类型补反射访问
   - 为 MyBatis 插件链接口补 JDK 动态代理

3. 这里最关键的一步是：
   - `RuntimeSerialization.registerLambdaCapturingClass(...)`
   - 它解决的是 `SerializedLambda.extract(...)` 在 Native 下反序列化隐藏 Lambda 类时出现 `ClassNotFoundException` 的问题

4. 实际踩坑结果也要记下来：
   - 我一开始把 `Feature` 写进了 `src/main/resources/META-INF/native-image/.../native-image.properties`
   - 但 Spring Boot `process-aot` 会在相同路径生成自己的 `native-image.properties`
   - 结果把我们自定义的 `Args=--features=...` 覆盖掉了
   - 最终稳定方案是把 `--features=com.ideaflow.servicelinklite.mybatisplusnativedemo.aot.MybatisPlusNativeRuntimeFeature` 直接写进 Maven `native` profile 的 `buildArgs`

### 11.4 2026-04-08 最新 Native 实测结果

在 2026-04-08 这轮重新打包并启动新的 Native 可执行文件后，下面这些能力已经全部在 Native 运行态实测通过：

1. `LambdaQueryWrapper`
   - `GET /api/users/search/lambda?nameKeyword=王`

2. `QueryWrapper`
   - `GET /api/users/search/query?nameKeyword=王`

3. `LambdaUpdateWrapper`
   - `PUT /api/users/1/email/lambda`

4. `UpdateWrapper`
   - `PUT /api/users/age/query`

5. `Wrappers.emptyWrapper()`
   - `GET /api/users/search/empty`

6. 分页查询
   - `GET /api/users/page?current=1&size=2`

7. 常规列表查询
   - `GET /api/users`

### 11.5 这一轮结论

基于 2026-04-08 的最终实测结果，现在可以明确下结论：

1. PR #7017 的核心方向对当前项目是可行的。

2. 真正必须迁的是“Native 构建期注册 Lambda capturing class”这条链，而不是单纯补业务层反射提示。

3. 第一批你要求优先支持的常用查询能力，现在已经在当前项目中全部跑通：
   - `LambdaQueryWrapper`
   - `QueryWrapper`
   - `LambdaUpdateWrapper`
   - `UpdateWrapper`
   - `Wrappers.emptyWrapper()`
   - 分页查询

4. 当前项目依然保留了稳定兜底路径：
   - 列表默认查询仍可走稳定查询实现
   - 分页接口仍保持当前稳定分页方式
   - 这样即使后面继续扩展更多 Wrapper 用法，也不会影响现有可运行能力

### 11.6 后续建议

现在这批常用查询已经打通，后面如果继续扩展，我建议优先按下面顺序推进：

1. 继续补更多常用 Lambda 条件能力：
   - `between`
   - `in`
   - `orderByAsc`
   - `orderByDesc`
   - `nested`
   - `or`

2. 如果后面要追求“尽量接近官方 PR 的完整形态”，可以再把当前这套本地 `aot` 兼容层继续收敛成一个独立模块，方便后续升级 MyBatis-Plus 时替换或移除。

## 12. Native 基础模块使用方式

为了避免 Native 支持逻辑散落到业务代码里，当前项目已经把这部分收敛成一个“小型基础模块”，核心入口如下：

1. 启动类注解：
   - `@EnableMybatisPlusNativeSupport`

2. 基础模块配置类：
   - `MybatisPlusNativeSupportSettings`

3. 基础模块执行类：
   - `MybatisPlusNativeSupportModule`

4. Native Feature 入口类：
   - `MybatisPlusNativeRuntimeFeature`

### 12.1 默认行为

默认情况下，只要你的实体、Mapper、Service、Controller 继续放在启动类所在主包 `com.ideaflow.servicelinklite.mybatisplusnativedemo` 下面，就不需要额外配置。

原因是：

1. `@EnableMybatisPlusNativeSupport` 默认会把启动类所在包加入扫描范围。
2. `MybatisPlusNativeSupportModule` 会统一扫描这些包下的类。
3. 对包含 `$deserializeLambda$` 的业务类，自动注册 `Lambda capturing class`。

### 12.2 如果后面新增了主包之外的实体模块

如果后面你的实体或 Mapper 放到了主包之外，比如：

- `com.ideaflow.common.entity`
- `com.ideaflow.common.mapper`
- `com.ideaflow.order.domain`

那就直接在启动类上补充扫描包即可，例如：

```java
@SpringBootApplication
@EnableMybatisPlusNativeSupport(scanPackages = {
        "com.ideaflow.common.entity",
        "com.ideaflow.common.mapper",
        "com.ideaflow.order.domain"
})
public class MybatisPlusNativeDemoApplication {
}
```

这样后续新增实体时，不需要再改 `Feature` 代码，也不需要到处补 Native 反射逻辑。

### 12.3 这套基础模块的边界

这套模块当前已经集中处理了下面这些 Native 能力：

1. Lambda capturing class 注册
2. MyBatis-Plus Wrapper 体系反射注册
3. 分页类型反射注册
4. MyBatis 插件链动态代理注册
5. MyBatis 基础设施反射注册

如果后面新增的是这些“更特殊”的能力，仍建议单独补一轮 Native 适配：

1. XML Mapper
2. 自定义 `TypeHandler`
3. 自定义 SQL Injector
4. 第三方 jar 中的实体与 Lambda 方法引用
5. 独立公共模块里的复杂 MyBatis 扩展
