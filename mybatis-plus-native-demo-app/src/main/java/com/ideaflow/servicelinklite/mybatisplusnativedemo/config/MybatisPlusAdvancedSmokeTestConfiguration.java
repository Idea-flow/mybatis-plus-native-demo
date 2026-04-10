package com.ideaflow.servicelinklite.mybatisplusnativedemo.config;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.DepartmentOrderSummaryReportItem;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserCreateRequest;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserDepartmentReportItem;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserLambdaEmailUpdateRequest;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserOrderReportItem;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.entity.User;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.service.ReportQueryService;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.service.UserService;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.service.XmlReportQueryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * 这是 MyBatis-Plus 高级能力冒烟测试配置类，
 * 用于在应用启动后自动验证 LambdaWrapper、标准分页、注解 SQL、XML SQL 和多包扫描在 Native 模式下的完整链路。
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "demo.advanced-smoke-test", name = "enabled", havingValue = "true", matchIfMissing = true)
public class MybatisPlusAdvancedSmokeTestConfiguration {

    /**
     * 日志对象。
     */
    private static final Logger log = LoggerFactory.getLogger(MybatisPlusAdvancedSmokeTestConfiguration.class);

    /**
     * 注册高级能力冒烟测试启动器。
     *
     * @param userService 用户业务服务
     * @param reportQueryService 注解 SQL 报表服务
     * @param xmlReportQueryService XML 报表服务
     * @return 应用启动执行器
     */
    @Bean
    ApplicationRunner mybatisPlusAdvancedSmokeTestRunner(
            UserService userService,
            ReportQueryService reportQueryService,
            XmlReportQueryService xmlReportQueryService) {
        return arguments -> runAdvancedSmokeTest(userService, reportQueryService, xmlReportQueryService);
    }

    /**
     * 执行高级能力冒烟测试。
     *
     * @param userService 用户业务服务
     * @param reportQueryService 注解 SQL 报表服务
     * @param xmlReportQueryService XML 报表服务
     */
    private void runAdvancedSmokeTest(
            UserService userService,
            ReportQueryService reportQueryService,
            XmlReportQueryService xmlReportQueryService) {
        Long createdUserId = null;
        String createdEmail = buildUniqueEmail("advanced");
        String updatedEmail = buildUniqueEmail("advanced-updated");
        try {
            createdUserId = verifyLambdaQueryAndUpdate(userService, createdEmail, updatedEmail);
            verifyPagination(userService);
            verifyAnnotationSql(reportQueryService);
            verifyXmlSql(xmlReportQueryService);
            log.info("MyBatis-Plus 高级能力冒烟测试通过，验证了 LambdaWrapper、分页、注解 SQL、XML SQL 与多包 Mapper 扫描");
        } finally {
            cleanupCreatedUser(userService, createdUserId);
        }
    }

    /**
     * 验证 LambdaQueryWrapper 和 LambdaUpdateWrapper。
     *
     * @param userService 用户业务服务
     * @param createdEmail 初始邮箱
     * @param updatedEmail 更新后邮箱
     * @return 新创建的用户主键
     */
    private Long verifyLambdaQueryAndUpdate(UserService userService, String createdEmail, String updatedEmail) {
        UserCreateRequest createRequest = new UserCreateRequest();
        createRequest.setName("NativeAdvancedUser");
        createRequest.setAge(29);
        createRequest.setEmail(createdEmail);
        User createdUser = userService.createUser(createRequest);
        if (createdUser == null || createdUser.getId() == null) {
            throw new IllegalStateException("高级冒烟测试失败：createUser 未成功创建测试用户");
        }

        List<User> lambdaQueriedUsers = userService.listUsersByLambdaQuery("NativeAdvanced", createdEmail, 20, 40);
        if (lambdaQueriedUsers.isEmpty()) {
            throw new IllegalStateException("高级冒烟测试失败：LambdaQueryWrapper 条件查询结果为空");
        }

        UserLambdaEmailUpdateRequest updateRequest = new UserLambdaEmailUpdateRequest();
        updateRequest.setEmail(updatedEmail);
        boolean updated = userService.updateUserEmailByLambda(createdUser.getId(), updateRequest);
        if (!updated) {
            throw new IllegalStateException("高级冒烟测试失败：LambdaUpdateWrapper 更新返回 false");
        }

        User updatedUser = userService.getUserById(createdUser.getId());
        if (updatedUser == null || !updatedEmail.equals(updatedUser.getEmail())) {
            throw new IllegalStateException("高级冒烟测试失败：LambdaUpdateWrapper 更新后邮箱校验失败");
        }
        return createdUser.getId();
    }

    /**
     * 验证标准 MyBatis-Plus 分页。
     *
     * @param userService 用户业务服务
     */
    private void verifyPagination(UserService userService) {
        Page<User> pageResult = userService.pageUsersByLambdaQuery(1, 2, null, null, null, null);
        if (pageResult == null || pageResult.getRecords() == null || pageResult.getRecords().isEmpty()) {
            throw new IllegalStateException("高级冒烟测试失败：MyBatis-Plus 分页结果为空");
        }
        if (pageResult.getSize() != 2) {
            throw new IllegalStateException("高级冒烟测试失败：分页 size 与请求值不一致");
        }
    }

    /**
     * 验证注解 SQL 两表和三表关联查询。
     *
     * @param reportQueryService 注解 SQL 报表服务
     */
    private void verifyAnnotationSql(ReportQueryService reportQueryService) {
        List<UserDepartmentReportItem> userDepartmentReports =
                reportQueryService.listUserDepartmentReports("研发", null);
        if (userDepartmentReports.isEmpty()) {
            throw new IllegalStateException("高级冒烟测试失败：注解 SQL 两表关联结果为空");
        }

        List<UserOrderReportItem> userOrderReports =
                reportQueryService.listUserOrderReports(null, "PAID", new BigDecimal("100"), null);
        if (userOrderReports.isEmpty()) {
            throw new IllegalStateException("高级冒烟测试失败：注解 SQL 三表关联结果为空");
        }

        List<DepartmentOrderSummaryReportItem> summaryReports =
                reportQueryService.listDepartmentOrderSummaryReports(null, BigDecimal.ZERO);
        if (summaryReports.isEmpty()) {
            throw new IllegalStateException("高级冒烟测试失败：注解 SQL 三表汇总结果为空");
        }
    }

    /**
     * 验证位于主包之外的 XML Mapper 查询。
     *
     * @param xmlReportQueryService XML 报表服务
     */
    private void verifyXmlSql(XmlReportQueryService xmlReportQueryService) {
        List<UserOrderReportItem> xmlUserOrderReports =
                xmlReportQueryService.listUserOrderReportsByXml("研发", "PAID", new BigDecimal("100"));
        if (xmlUserOrderReports.isEmpty()) {
            throw new IllegalStateException("高级冒烟测试失败：XML 三表明细结果为空");
        }

        List<DepartmentOrderSummaryReportItem> xmlSummaryReports =
                xmlReportQueryService.listDepartmentOrderSummariesByXml(null, BigDecimal.ZERO);
        if (xmlSummaryReports.isEmpty()) {
            throw new IllegalStateException("高级冒烟测试失败：XML 三表汇总结果为空");
        }
    }

    /**
     * 生成唯一邮箱。
     *
     * @param prefix 邮箱前缀
     * @return 唯一邮箱
     */
    private String buildUniqueEmail(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().replace("-", "") + "@example.com";
    }

    /**
     * 清理高级冒烟测试创建的用户。
     *
     * @param userService 用户业务服务
     * @param createdUserId 已创建的用户主键
     */
    private void cleanupCreatedUser(UserService userService, Long createdUserId) {
        if (createdUserId == null) {
            return;
        }
        try {
            userService.deleteUser(createdUserId);
        } catch (Exception exception) {
            log.warn("清理 MyBatis-Plus 高级冒烟测试数据时发生异常，userId={}", createdUserId, exception);
        }
    }
}
