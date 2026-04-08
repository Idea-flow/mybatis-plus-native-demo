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
