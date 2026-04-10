package com.ideaflow.servicelinklite.mybatisplusnativedemo.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserBatchAgeUpdateRequest;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserCreateRequest;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserLambdaEmailUpdateRequest;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserUpdateRequest;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.entity.User;

import java.util.List;

/**
 * 这是用户业务层接口，用于定义用户增删改查的业务能力。
 */
public interface UserService extends IService<User> {

    /**
     * 创建一个新用户。
     *
     * @param request 创建用户请求参数
     * @return 创建完成后的用户信息
     */
    User createUser(UserCreateRequest request);

    /**
     * 根据主键查询单个用户。
     *
     * @param id 用户主键
     * @return 查询到的用户信息，不存在时返回 null
     */
    User getUserById(Long id);

    /**
     * 查询全部用户列表。
     *
     * @return 用户列表
     */
    List<User> listUsers();

    /**
     * 使用 LambdaQueryWrapper 执行常用条件查询。
     *
     * @param nameKeyword 用户名关键字
     * @param emailKeyword 邮箱关键字
     * @param minAge 最小年龄
     * @param maxAge 最大年龄
     * @return 查询结果列表
     */
    List<User> listUsersByLambdaQuery(String nameKeyword, String emailKeyword, Integer minAge, Integer maxAge);

    /**
     * 使用 QueryWrapper 执行常用条件查询。
     *
     * @param nameKeyword 用户名关键字
     * @param emailKeyword 邮箱关键字
     * @param minAge 最小年龄
     * @param maxAge 最大年龄
     * @return 查询结果列表
     */
    List<User> listUsersByQueryWrapper(String nameKeyword, String emailKeyword, Integer minAge, Integer maxAge);

    /**
     * 使用 Wrappers.emptyWrapper 执行空条件查询。
     *
     * @return 查询结果列表
     */
    List<User> listUsersByEmptyWrapper();

    /**
     * 使用标准 MyBatis-Plus 分页能力执行分页查询。
     * 该方法用于验证 `page(Page, LambdaQueryWrapper)` 在 Native 模式下也能正常工作。
     *
     * @param current 当前页
     * @param size 每页条数
     * @param nameKeyword 用户名关键字
     * @param emailKeyword 邮箱关键字
     * @param minAge 最小年龄
     * @param maxAge 最大年龄
     * @return 分页结果
     */
    Page<User> pageUsersByLambdaQuery(long current, long size, String nameKeyword, String emailKeyword, Integer minAge, Integer maxAge);

    /**
     * 使用 LambdaUpdateWrapper 按主键更新邮箱。
     *
     * @param id 用户主键
     * @param request 更新邮箱请求
     * @return 是否更新成功
     */
    boolean updateUserEmailByLambda(Long id, UserLambdaEmailUpdateRequest request);

    /**
     * 使用 UpdateWrapper 按名称关键字批量更新年龄。
     *
     * @param request 批量更新年龄请求
     * @return 更新成功的记录数
     */
    int updateUserAgeByQueryWrapper(UserBatchAgeUpdateRequest request);

    /**
     * 根据主键更新用户信息。
     *
     * @param id 用户主键
     * @param request 更新用户请求参数
     * @return 更新完成后的用户信息，不存在时返回 null
     */
    User updateUser(Long id, UserUpdateRequest request);

    /**
     * 根据主键删除用户。
     *
     * @param id 用户主键
     * @return 删除是否成功
     */
    boolean deleteUser(Long id);
}
