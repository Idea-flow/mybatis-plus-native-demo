package com.ideaflow.servicelinklite.mybatisplusnativedemo.support;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.entity.User;

/**
 * 这是用户 Lambda 列注册类，
 * 用于集中管理 Native 模式下需要复用的字段方法引用，避免业务代码里分散生成隐藏 Lambda 类。
 */
public final class UserLambdaColumnRegistry {

    /**
     * 用户主键字段的 Lambda 方法引用。
     */
    private static final SFunction<User, Long> ID = User::getId;

    /**
     * 用户名称字段的 Lambda 方法引用。
     */
    private static final SFunction<User, String> NAME = User::getName;

    /**
     * 用户年龄字段的 Lambda 方法引用。
     */
    private static final SFunction<User, Integer> AGE = User::getAge;

    /**
     * 用户邮箱字段的 Lambda 方法引用。
     */
    private static final SFunction<User, String> EMAIL = User::getEmail;

    /**
     * 私有构造方法，禁止外部实例化工具类。
     */
    private UserLambdaColumnRegistry() {
    }

    /**
     * 获取用户主键字段的 Lambda 方法引用。
     *
     * @return 主键字段 Lambda
     */
    public static SFunction<User, Long> id() {
        return ID;
    }

    /**
     * 获取用户名称字段的 Lambda 方法引用。
     *
     * @return 名称字段 Lambda
     */
    public static SFunction<User, String> name() {
        return NAME;
    }

    /**
     * 获取用户年龄字段的 Lambda 方法引用。
     *
     * @return 年龄字段 Lambda
     */
    public static SFunction<User, Integer> age() {
        return AGE;
    }

    /**
     * 获取用户邮箱字段的 Lambda 方法引用。
     *
     * @return 邮箱字段 Lambda
     */
    public static SFunction<User, String> email() {
        return EMAIL;
    }
}
