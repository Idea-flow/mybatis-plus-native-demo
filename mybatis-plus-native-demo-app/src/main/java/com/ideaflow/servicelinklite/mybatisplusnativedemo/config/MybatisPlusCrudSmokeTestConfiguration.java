package com.ideaflow.servicelinklite.mybatisplusnativedemo.config;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.entity.User;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.UUID;

/**
 * 这是 MyBatis-Plus 单表 CRUD 冒烟测试配置类，
 * 用于在应用启动后自动执行一次最小范围的新增、查询、删除验证，确认 starter 不会破坏标准 MyBatis-Plus 用法。
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "demo.crud-smoke-test", name = "enabled", havingValue = "true", matchIfMissing = true)
public class MybatisPlusCrudSmokeTestConfiguration {

    /**
     * 日志对象。
     */
    private static final Logger log = LoggerFactory.getLogger(MybatisPlusCrudSmokeTestConfiguration.class);

    /**
     * 注册单表 CRUD 冒烟测试启动器。
     *
     * @param userService 用户业务服务
     * @return 应用启动执行器
     */
    @Bean
    ApplicationRunner mybatisPlusCrudSmokeTestRunner(UserService userService) {
        return arguments -> runCrudSmokeTest(userService);
    }

    /**
     * 执行单表 CRUD 冒烟测试。
     * 这里故意只使用最常见的 MyBatis-Plus 标准能力：
     * `save`、`getById`、`list(QueryWrapper)`、`removeById`。
     *
     * @param userService 用户业务服务
     */
    private void runCrudSmokeTest(UserService userService) {
        Long createdUserId = null;
        String smokeEmail = buildSmokeTestEmail();
        try {
            User user = buildSmokeTestUser(smokeEmail);
            boolean saved = userService.save(user);
            if (!saved || user.getId() == null) {
                throw new IllegalStateException("MyBatis-Plus save 冒烟测试失败，用户未成功保存");
            }
            createdUserId = user.getId();

            User foundUser = userService.getById(createdUserId);
            if (foundUser == null) {
                throw new IllegalStateException("MyBatis-Plus getById 冒烟测试失败，未查询到刚创建的用户");
            }

            List<User> queriedUsers = userService.list(
                    Wrappers.<User>query()
                            .eq("email", smokeEmail)
                            .orderByDesc("id")
            );
            if (queriedUsers.isEmpty()) {
                throw new IllegalStateException("MyBatis-Plus list(QueryWrapper) 冒烟测试失败，条件查询结果为空");
            }

            boolean removed = userService.removeById(createdUserId);
            if (!removed) {
                throw new IllegalStateException("MyBatis-Plus removeById 冒烟测试失败，删除返回 false");
            }

            User deletedUser = userService.getById(createdUserId);
            if (deletedUser != null) {
                throw new IllegalStateException("MyBatis-Plus removeById 冒烟测试失败，删除后仍能查到用户");
            }

            log.info("MyBatis-Plus 单表 CRUD 冒烟测试通过，验证了 save/getById/list/removeById 标准语法可正常访问数据库");
        } finally {
            cleanupSmokeTestUser(userService, createdUserId);
        }
    }

    /**
     * 构建单表冒烟测试用户。
     *
     * @param smokeEmail 冒烟测试邮箱
     * @return 用户对象
     */
    private User buildSmokeTestUser(String smokeEmail) {
        User user = new User();
        user.setName("NativeSmokeUser");
        user.setAge(26);
        user.setEmail(smokeEmail);
        return user;
    }

    /**
     * 生成唯一的冒烟测试邮箱，
     * 避免重复启动时因为测试数据重名导致判断受影响。
     *
     * @return 唯一邮箱
     */
    private String buildSmokeTestEmail() {
        return "native-smoke-" + UUID.randomUUID().toString().replace("-", "") + "@example.com";
    }

    /**
     * 在异常场景下兜底清理测试数据。
     *
     * @param userService 用户业务服务
     * @param createdUserId 已创建的测试用户主键
     */
    private void cleanupSmokeTestUser(UserService userService, Long createdUserId) {
        if (createdUserId == null) {
            return;
        }
        try {
            userService.removeById(createdUserId);
        } catch (Exception exception) {
            log.warn("清理 MyBatis-Plus 单表 CRUD 冒烟测试数据时发生异常，userId={}", createdUserId, exception);
        }
    }
}
