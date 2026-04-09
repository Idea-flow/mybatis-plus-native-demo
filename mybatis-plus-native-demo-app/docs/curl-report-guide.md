# 关联查询测试接口说明

这份文档用于测试当前示例工程新增的两表关联和三表关联接口。

## 1. 启动应用

当前报表查询已经切换为基于 MyBatis-Plus Mapper 自定义 SQL 的实现方式。

你可以按下面两种方式启动：

### 1.1 使用 JVM 方式启动

适合先验证业务接口是否正常：

```bash
cd /Users/wangpenglong/projects/java/mybatis-plus-native-demo
./mvnw -q -DskipTests package
java -jar mybatis-plus-native-demo-app/target/mybatis-plus-native-demo-app-0.0.1-SNAPSHOT.jar
```

### 1.2 使用 Native 方式启动

适合继续验证 `mybatis-plus-native-support-spring-boot-starter` 在 Native Image 下的通用性：

```bash
cd /Users/wangpenglong/projects/java/mybatis-plus-native-demo
./mvnw -q -Pnative -pl mybatis-plus-native-demo-app -am -DskipTests package
cd mybatis-plus-native-demo-app
./target/mybatis-plus-native-demo-app
```

默认服务地址：

```bash
http://127.0.0.1:20003
```

## 2. 初始化后的演示数据

启动后会自动准备以下三张业务表数据：

1. `sys_user`
2. `sys_department`
3. `biz_order`

当前预置部门：

1. `DEV` 研发部
2. `OPS` 运维部
3. `SALE` 销售部

当前预置用户：

1. 张三，研发部
2. 李四，运维部
3. 王五，研发部
4. 赵六，销售部

当前预置订单状态：

1. `NEW`
2. `PAID`
3. `CANCELLED`

## 3. 两表关联接口

接口地址：

```bash
GET /api/reports/user-departments
```

参数说明：

1. `departmentName`
   部门名称模糊匹配，可选。

2. `userNameKeyword`
   用户姓名关键字模糊匹配，可选。

### 3.1 查询全部用户部门关联数据

```bash
curl "http://127.0.0.1:20003/api/reports/user-departments"
```

### 3.2 按部门名称筛选

```bash
curl "http://127.0.0.1:20003/api/reports/user-departments?departmentName=%E7%A0%94%E5%8F%91"
```

### 3.3 按用户名关键字筛选

```bash
curl "http://127.0.0.1:20003/api/reports/user-departments?userNameKeyword=%E5%BC%A0"
```

## 4. 三表关联明细接口

接口地址：

```bash
GET /api/reports/user-orders
```

参数说明：

1. `userNameKeyword`
   用户姓名关键字模糊匹配，可选。

2. `orderStatus`
   订单状态精确匹配，可选。

3. `minAmount`
   最小订单金额，可选。

4. `maxAmount`
   最大订单金额，可选。

### 4.1 查询全部三表关联明细

```bash
curl "http://127.0.0.1:20003/api/reports/user-orders"
```

### 4.2 查询已支付订单

```bash
curl "http://127.0.0.1:20003/api/reports/user-orders?orderStatus=PAID"
```

### 4.3 查询金额区间订单

```bash
curl "http://127.0.0.1:20003/api/reports/user-orders?minAmount=100&maxAmount=1000"
```

### 4.4 查询指定用户的订单

```bash
curl "http://127.0.0.1:20003/api/reports/user-orders?userNameKeyword=%E7%8E%8B"
```

## 5. 三表聚合汇总接口

接口地址：

```bash
GET /api/reports/department-order-summaries
```

参数说明：

1. `departmentName`
   部门名称模糊匹配，可选。

2. `minTotalAmount`
   部门累计订单金额下限，可选。

### 5.1 查询全部部门汇总

```bash
curl "http://127.0.0.1:20003/api/reports/department-order-summaries"
```

### 5.2 查询累计金额不低于 500 的部门

```bash
curl "http://127.0.0.1:20003/api/reports/department-order-summaries?minTotalAmount=500"
```

### 5.3 查询指定部门汇总

```bash
curl "http://127.0.0.1:20003/api/reports/department-order-summaries?departmentName=%E8%BF%90%E7%BB%B4"
```

## 6. 返回字段说明

### 6.1 `/api/reports/user-departments`

主要字段：

1. `userId`
2. `userName`
3. `age`
4. `email`
5. `departmentId`
6. `departmentCode`
7. `departmentName`
8. `managerName`
9. `userCreateTime`

### 6.2 `/api/reports/user-orders`

主要字段：

1. `orderId`
2. `orderNo`
3. `userId`
4. `userName`
5. `email`
6. `departmentName`
7. `orderAmount`
8. `orderStatus`
9. `remark`
10. `createTime`

### 6.3 `/api/reports/department-order-summaries`

主要字段：

1. `departmentId`
2. `departmentCode`
3. `departmentName`
4. `managerName`
5. `userCount`
6. `orderCount`
7. `paidOrderCount`
8. `totalOrderAmount`
9. `latestOrderTime`
