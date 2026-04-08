package com.ideaflow.servicelinklite.mybatisplusnativedemo.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserCreateRequest;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserUpdateRequest;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.entity.User;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.mapper.UserMapper;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.service.UserService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 这是用户业务层实现类，用于封装用户的增删改查具体逻辑。
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    /**
     * 新增一个用户并返回保存后的完整信息。
     *
     * @param request 创建用户请求参数
     * @return 保存完成后的用户信息
     */
    @Override
    public User createUser(UserCreateRequest request) {
        User user = new User();
        user.setName(request.getName());
        user.setAge(request.getAge());
        user.setEmail(request.getEmail());
        save(user);
        return getById(user.getId());
    }

    /**
     * 根据主键查询用户详情。
     *
     * @param id 用户主键
     * @return 查询到的用户信息
     */
    @Override
    public User getUserById(Long id) {
        return getById(id);
    }

    /**
     * 查询全部用户，并按主键倒序返回结果。
     *
     * @return 用户列表
     */
    @Override
    public List<User> listUsers() {
        return list(Wrappers.<User>lambdaQuery().orderByDesc(User::getId));
    }

    /**
     * 根据主键更新用户的基本信息。
     *
     * @param id 用户主键
     * @param request 更新用户请求参数
     * @return 更新后的用户信息，不存在时返回 null
     */
    @Override
    public User updateUser(Long id, UserUpdateRequest request) {
        User user = getById(id);
        if (user == null) {
            return null;
        }

        user.setName(request.getName());
        user.setAge(request.getAge());
        user.setEmail(request.getEmail());
        updateById(user);
        return getById(id);
    }

    /**
     * 根据主键删除用户数据。
     *
     * @param id 用户主键
     * @return 删除是否成功
     */
    @Override
    public boolean deleteUser(Long id) {
        return removeById(id);
    }
}
