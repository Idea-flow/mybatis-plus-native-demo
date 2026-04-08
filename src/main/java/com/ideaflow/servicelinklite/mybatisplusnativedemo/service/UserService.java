package com.ideaflow.servicelinklite.mybatisplusnativedemo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserCreateRequest;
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
