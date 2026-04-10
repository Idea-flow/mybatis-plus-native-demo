package com.ideaflow.servicelinklite.mybatisplusnativedemo.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.common.ApiResponse;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserBatchAgeUpdateRequest;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserCreateRequest;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserLambdaEmailUpdateRequest;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserUpdateRequest;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.entity.User;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 这是用户控制器类，用于暴露用户增删改查的 REST 接口。
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    /**
     * 用户业务服务对象。
     */
    private final UserService userService;

    /**
     * 通过构造器注入用户业务服务。
     *
     * @param userService 用户业务服务对象
     */
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 新增一个用户。
     *
     * @param request 创建用户请求参数
     * @return 新增结果
     */
    @PostMapping
    public ApiResponse<User> createUser(@Valid @RequestBody UserCreateRequest request) {
        User user = userService.createUser(request);
        return ApiResponse.success("新增用户成功", user);
    }

    /**
     * 根据主键查询用户详情。
     *
     * @param id 用户主键
     * @return 查询结果
     */
    @GetMapping("/{id}")
    public ApiResponse<User> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        if (user == null) {
            return ApiResponse.fail("用户不存在");
        }
        return ApiResponse.success("查询用户成功", user);
    }

    /**
     * 查询全部用户列表。
     *
     * @return 用户列表结果
     */
    @GetMapping
    public ApiResponse<List<User>> listUsers() {
        return ApiResponse.success("查询用户列表成功", userService.listUsers());
    }

    /**
     * 使用 LambdaQueryWrapper 执行常用条件查询。
     *
     * @param nameKeyword 用户名关键字
     * @param emailKeyword 邮箱关键字
     * @param minAge 最小年龄
     * @param maxAge 最大年龄
     * @return 查询结果
     */
    @GetMapping("/search/lambda")
    public ApiResponse<List<User>> listUsersByLambdaQuery(
            @RequestParam(required = false) String nameKeyword,
            @RequestParam(required = false) String emailKeyword,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge) {
        return ApiResponse.success(
                "LambdaQueryWrapper 查询成功",
                userService.listUsersByLambdaQuery(nameKeyword, emailKeyword, minAge, maxAge)
        );
    }

    /**
     * 使用 QueryWrapper 执行常用条件查询。
     *
     * @param nameKeyword 用户名关键字
     * @param emailKeyword 邮箱关键字
     * @param minAge 最小年龄
     * @param maxAge 最大年龄
     * @return 查询结果
     */
    @GetMapping("/search/query")
    public ApiResponse<List<User>> listUsersByQueryWrapper(
            @RequestParam(required = false) String nameKeyword,
            @RequestParam(required = false) String emailKeyword,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge) {
        return ApiResponse.success(
                "QueryWrapper 查询成功",
                userService.listUsersByQueryWrapper(nameKeyword, emailKeyword, minAge, maxAge)
        );
    }

    /**
     * 使用 Wrappers.emptyWrapper 执行空条件查询。
     *
     * @return 查询结果
     */
    @GetMapping("/search/empty")
    public ApiResponse<List<User>> listUsersByEmptyWrapper() {
        return ApiResponse.success("EmptyWrapper 查询成功", userService.listUsersByEmptyWrapper());
    }

    /**
     * 执行标准 MyBatis-Plus 分页查询。
     * 该接口用于验证 `page(Page, LambdaQueryWrapper)` 在 Native 模式下的可用性。
     *
     * @param current 当前页
     * @param size 每页条数
     * @param nameKeyword 用户名关键字
     * @param emailKeyword 邮箱关键字
     * @param minAge 最小年龄
     * @param maxAge 最大年龄
     * @return 分页结果
     */
    @GetMapping("/page")
    public ApiResponse<Page<User>> pageUsersByLambdaQuery(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String nameKeyword,
            @RequestParam(required = false) String emailKeyword,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge) {
        return ApiResponse.success(
                "分页查询成功",
                userService.pageUsersByLambdaQuery(current, size, nameKeyword, emailKeyword, minAge, maxAge)
        );
    }

    /**
     * 使用 LambdaUpdateWrapper 按主键更新邮箱。
     *
     * @param id 用户主键
     * @param request 更新邮箱请求
     * @return 更新结果
     */
    @PutMapping("/{id}/email/lambda")
    public ApiResponse<Boolean> updateUserEmailByLambda(
            @PathVariable Long id,
            @Valid @RequestBody UserLambdaEmailUpdateRequest request) {
        boolean updated = userService.updateUserEmailByLambda(id, request);
        if (!updated) {
            return ApiResponse.fail("用户不存在或邮箱未发生变化");
        }
        return ApiResponse.success("LambdaUpdateWrapper 更新邮箱成功", true);
    }

    /**
     * 使用 UpdateWrapper 按名称关键字批量更新年龄。
     *
     * @param request 批量更新年龄请求
     * @return 更新结果
     */
    @PutMapping("/age/query")
    public ApiResponse<Integer> updateUserAgeByQueryWrapper(@Valid @RequestBody UserBatchAgeUpdateRequest request) {
        int updatedCount = userService.updateUserAgeByQueryWrapper(request);
        return ApiResponse.success("UpdateWrapper 批量更新年龄成功", updatedCount);
    }

    /**
     * 根据主键更新用户信息。
     *
     * @param id 用户主键
     * @param request 更新用户请求参数
     * @return 更新结果
     */
    @PutMapping("/{id}")
    public ApiResponse<User> updateUser(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
        User user = userService.updateUser(id, request);
        if (user == null) {
            return ApiResponse.fail("用户不存在，无法更新");
        }
        return ApiResponse.success("更新用户成功", user);
    }

    /**
     * 根据主键删除用户。
     *
     * @param id 用户主键
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> deleteUser(@PathVariable Long id) {
        User user = userService.getUserById(id);
        if (user == null) {
            return ApiResponse.fail("用户不存在，无法删除");
        }
        boolean deleted = userService.deleteUser(id);
        return ApiResponse.success("删除用户成功", deleted);
    }
}
