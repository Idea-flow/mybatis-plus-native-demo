package com.ideaflow.servicelinklite.mybatisplusnativedemo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ideaflow.servicelinklite.mybatisplusnativedemo.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 这是用户数据访问层接口，用于通过 MyBatis-Plus 操作用户表数据。
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
