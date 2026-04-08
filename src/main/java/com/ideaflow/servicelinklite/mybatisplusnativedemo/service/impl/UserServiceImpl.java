package com.ideaflow.servicelinklite.mybatisplusnativedemo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserBatchAgeUpdateRequest;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserCreateRequest;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserLambdaEmailUpdateRequest;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.dto.UserUpdateRequest;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.entity.User;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.mapper.UserMapper;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.service.UserService;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.support.UserLambdaColumnRegistry;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Comparator;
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
     * 查询全部用户，并使用 LambdaQueryWrapper 按主键倒序返回结果。
     *
     * @return 用户列表
     */
    @Override
    public List<User> listUsers() {
        return listUsersByQueryWrapper(null, null, null, null);
    }

    /**
     * 使用 LambdaQueryWrapper 查询用户列表，
     * 适合大多数基于字段方法引用的常用查询场景。
     *
     * @param nameKeyword 用户名关键字
     * @param emailKeyword 邮箱关键字
     * @param minAge 最小年龄
     * @param maxAge 最大年龄
     * @return 查询结果列表
     */
    @Override
    public List<User> listUsersByLambdaQuery(String nameKeyword, String emailKeyword, Integer minAge, Integer maxAge) {
        LambdaQueryWrapper<User> wrapper = Wrappers.lambdaQuery(User.class)
                .like(StringUtils.hasText(nameKeyword), UserLambdaColumnRegistry.name(), nameKeyword)
                .like(StringUtils.hasText(emailKeyword), UserLambdaColumnRegistry.email(), emailKeyword)
                .ge(minAge != null, UserLambdaColumnRegistry.age(), minAge)
                .le(maxAge != null, UserLambdaColumnRegistry.age(), maxAge)
                .orderByDesc(UserLambdaColumnRegistry.id());
        return list(wrapper);
    }

    /**
     * 使用 QueryWrapper 查询用户列表，
     * 适合按字符串列名动态构造查询条件的场景。
     *
     * @param nameKeyword 用户名关键字
     * @param emailKeyword 邮箱关键字
     * @param minAge 最小年龄
     * @param maxAge 最大年龄
     * @return 查询结果列表
     */
    @Override
    public List<User> listUsersByQueryWrapper(String nameKeyword, String emailKeyword, Integer minAge, Integer maxAge) {
        QueryWrapper<User> wrapper = Wrappers.query();
        wrapper.like(StringUtils.hasText(nameKeyword), "name", nameKeyword)
                .like(StringUtils.hasText(emailKeyword), "email", emailKeyword)
                .ge(minAge != null, "age", minAge)
                .le(maxAge != null, "age", maxAge)
                .orderByDesc("id");
        return list(wrapper);
    }

    /**
     * 使用 Wrappers.emptyWrapper 执行空条件查询，
     * 主要用于验证 EmptyWrapper 在 Native 模式下的可用性。
     *
     * @return 查询结果列表
     */
    @Override
    public List<User> listUsersByEmptyWrapper() {
        List<User> users = baseMapper.selectList(Wrappers.emptyWrapper());
        users.sort(Comparator.comparing(User::getId, Comparator.nullsLast(Long::compareTo)).reversed());
        return users;
    }

    /**
     * 执行分页查询并返回包含总数和分页记录的结果对象。
     * 当前 Native 场景下先复用 QueryWrapper 路径，
     * 避免分页查询同时叠加 Lambda 提取与 Mapper 默认方法元数据的双重兼容问题。
     *
     * @param current 当前页
     * @param size 每页条数
     * @param nameKeyword 用户名关键字
     * @param emailKeyword 邮箱关键字
     * @param minAge 最小年龄
     * @param maxAge 最大年龄
     * @return 分页结果
     */
    @Override
    public Page<User> pageUsersByLambdaQuery(long current, long size, String nameKeyword, String emailKeyword, Integer minAge, Integer maxAge) {
        Page<User> page = Page.of(current, size);
        QueryWrapper<User> countWrapper = buildUserQueryWrapper(nameKeyword, emailKeyword, minAge, maxAge);
        long total = baseMapper.selectCount(countWrapper);

        QueryWrapper<User> dataWrapper = buildUserQueryWrapper(nameKeyword, emailKeyword, minAge, maxAge);
        long pageSize = Math.max(size, 1L);
        long currentPage = Math.max(current, 1L);
        long offset = (currentPage - 1) * pageSize;
        dataWrapper.orderByDesc("id").last("LIMIT " + offset + "," + pageSize);

        page.setCurrent(currentPage);
        page.setSize(pageSize);
        page.setTotal(total);
        page.setRecords(baseMapper.selectList(dataWrapper));
        return page;
    }

    /**
     * 构建用户查询的公共 QueryWrapper。
     * 这样列表、分页等稳定路径可以复用相同的过滤条件，避免多处重复拼接。
     *
     * @param nameKeyword 用户名关键字
     * @param emailKeyword 邮箱关键字
     * @param minAge 最小年龄
     * @param maxAge 最大年龄
     * @return 公共查询条件
     */
    private QueryWrapper<User> buildUserQueryWrapper(String nameKeyword, String emailKeyword, Integer minAge, Integer maxAge) {
        QueryWrapper<User> wrapper = Wrappers.query();
        wrapper.like(StringUtils.hasText(nameKeyword), "name", nameKeyword)
                .like(StringUtils.hasText(emailKeyword), "email", emailKeyword)
                .ge(minAge != null, "age", minAge)
                .le(maxAge != null, "age", maxAge);
        return wrapper;
    }

    /**
     * 使用 LambdaUpdateWrapper 按主键更新邮箱，
     * 适合基于字段方法引用的单字段更新场景。
     *
     * @param id 用户主键
     * @param request 更新邮箱请求
     * @return 是否更新成功
     */
    @Override
    public boolean updateUserEmailByLambda(Long id, UserLambdaEmailUpdateRequest request) {
        LambdaUpdateWrapper<User> wrapper = Wrappers.lambdaUpdate(User.class)
                .eq(UserLambdaColumnRegistry.id(), id)
                .set(UserLambdaColumnRegistry.email(), request.getEmail());
        return update(wrapper);
    }

    /**
     * 使用 UpdateWrapper 按名称关键字批量更新年龄，
     * 适合按列名字符串拼接条件的批量更新场景。
     *
     * @param request 批量更新年龄请求
     * @return 更新成功的记录数
     */
    @Override
    public int updateUserAgeByQueryWrapper(UserBatchAgeUpdateRequest request) {
        UpdateWrapper<User> wrapper = Wrappers.update();
        wrapper.like("name", request.getNameKeyword())
                .set("age", request.getAge());
        return baseMapper.update(null, wrapper);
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
