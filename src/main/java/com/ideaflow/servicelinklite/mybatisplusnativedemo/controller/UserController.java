package com.ideaflow.servicelinklite.mybatisplusnativedemo.controller;

import com.ideaflow.servicelinklite.mybatisplusnativedemo.common.ApiResponse;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserCreateRequest;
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
