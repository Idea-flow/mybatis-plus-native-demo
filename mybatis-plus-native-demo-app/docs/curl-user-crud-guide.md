# 单表 CRUD 测试接口说明

这份文档用于验证当前示例工程在引入 `mybatis-plus-native-support-spring-boot-starter` 后，
标准 MyBatis-Plus 单表 `新增 / 查询 / 删除` 语法是否可以正常工作。

## 1. 启动方式

### 1.1 JVM 方式启动

```bash
cd /Users/wangpenglong/projects/java/mybatis-plus-native-demo
./mvnw -q -DskipTests package
java -jar mybatis-plus-native-demo-app/target/mybatis-plus-native-demo-app-0.0.1-SNAPSHOT.jar
```

### 1.2 Native 方式启动

```bash
cd /Users/wangpenglong/projects/java/mybatis-plus-native-demo
./mvnw -q -Pnative -pl mybatis-plus-native-demo-app -am -DskipTests package
cd mybatis-plus-native-demo-app
./target/mybatis-plus-native-demo-app
```

默认地址：

```bash
http://127.0.0.1:20003
```

## 2. 启动日志验证点

应用启动后会自动执行一次单表 CRUD 冒烟测试，内部使用的是标准 MyBatis-Plus 语法：

1. `save`
2. `getById`
3. `list(QueryWrapper)`
4. `removeById`

如果日志中出现下面这句，说明 starter 至少已经支持了最小单表数据库交互：

```text
MyBatis-Plus 单表 CRUD 冒烟测试通过
```

## 3. 测试接口

下面这组命令已经在 2026-04-10 对 Native 二进制实际验证通过。

### 3.1 新增用户

接口：

```bash
POST /api/users
```

示例：

```bash
curl -i -X POST "http://127.0.0.1:20003/api/users" \
  --json '{
    "name": "NativeStarterUser",
    "age": 28,
    "email": "native-starter-user@example.com"
  }'
```

示例返回关键字段：

```json
{
  "success": true,
  "message": "新增用户成功",
  "data": {
    "id": 10,
    "name": "NativeStarterUser"
  }
}
```

### 3.2 根据主键查询用户

接口：

```bash
GET /api/users/{id}
```

示例：

```bash
curl -i "http://127.0.0.1:20003/api/users/10"
```

### 3.3 查询全部用户

接口：

```bash
GET /api/users
```

示例：

```bash
curl -i "http://127.0.0.1:20003/api/users"
```

### 3.4 条件查询用户

接口：

```bash
GET /api/users/search/query
```

示例：

```bash
curl -i "http://127.0.0.1:20003/api/users/search/query?nameKeyword=NativeStarter&minAge=20&maxAge=40"
```

### 3.5 删除用户

接口：

```bash
DELETE /api/users/{id}
```

示例：

```bash
curl -i -X DELETE "http://127.0.0.1:20003/api/users/10"
```

## 4. 当前这一版验证目标

这一版先验证最基础的通用性：

1. 标准 `@Mapper` 和 `@MapperScan` 项目结构可用
2. 标准 MyBatis-Plus 单表 `save/getById/list/removeById` 可用
3. 应用可以编译为 Native Image
4. Native 启动后可以正常访问 MySQL，不出现反射、代理、Lambda、Mapper 装配异常

联表、自定义 SQL、LambdaWrapper 更复杂的能力，下一步再继续扩大验证范围。
