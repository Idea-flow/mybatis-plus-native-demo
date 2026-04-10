# 高级 Native 场景测试接口说明

这份文档用于验证当前示例工程在引入 `mybatis-plus-native-support-spring-boot-starter` 后，
以下常见 MyBatis-Plus 场景在 Native 模式下都可以正常工作：

1. `LambdaQueryWrapper`
2. `LambdaUpdateWrapper`
3. 标准 MyBatis-Plus 分页
4. 注解 SQL 两表和三表关联
5. XML Mapper 三表关联
6. 主包之外 Mapper 的多包扫描

## 1. 启动方式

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

应用启动后会自动执行一轮高级能力冒烟测试。

如果日志中出现下面这句，说明以下能力已经被 starter 带通：

```text
MyBatis-Plus 高级能力冒烟测试通过
```

## 3. LambdaQueryWrapper 查询

```bash
curl -i "http://127.0.0.1:20003/api/users/search/lambda?nameKeyword=%E7%8E%8B&minAge=20&maxAge=40"
```

## 4. LambdaUpdateWrapper 更新

先创建一个用户：

```bash
curl -i -X POST "http://127.0.0.1:20003/api/users" \
  --json '{
    "name": "LambdaUser",
    "age": 31,
    "email": "lambda-user@example.com"
  }'
```

假设返回的用户主键为 `11`，更新邮箱：

```bash
curl -i -X PUT "http://127.0.0.1:20003/api/users/11/email/lambda" \
  --json '{
    "email": "lambda-user-updated@example.com"
  }'
```

## 5. 标准分页查询

```bash
curl -i "http://127.0.0.1:20003/api/users/page?current=1&size=2&nameKeyword=%E7%8E%8B"
```

## 6. 注解 SQL 两表关联查询

```bash
curl -i "http://127.0.0.1:20003/api/reports/user-departments?departmentName=%E7%A0%94%E5%8F%91"
```

## 7. 注解 SQL 三表关联查询

```bash
curl -i "http://127.0.0.1:20003/api/reports/user-orders?orderStatus=PAID&minAmount=100"
```

## 8. 注解 SQL 三表汇总查询

```bash
curl -i "http://127.0.0.1:20003/api/reports/department-order-summaries?minTotalAmount=0"
```

## 9. XML Mapper 三表明细查询

这个接口背后使用的是位于主包之外的 XML Mapper，
用于验证 `@MapperScan` 多包扫描和 XML 资源在 Native 模式下的兼容性。

```bash
curl -i "http://127.0.0.1:20003/api/reports/xml/user-orders?departmentName=%E7%A0%94%E5%8F%91&orderStatus=PAID&minAmount=100"
```

## 10. XML Mapper 三表汇总查询

```bash
curl -i "http://127.0.0.1:20003/api/reports/xml/department-order-summaries?minTotalAmount=0"
```
