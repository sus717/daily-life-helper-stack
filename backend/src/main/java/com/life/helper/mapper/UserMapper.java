package com.life.helper.mapper;

import com.life.helper.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户管理Mapper接口
 */
@Mapper
public interface UserMapper {

    /**
     * 根据用户名查询用户
     */
    User selectByUsername(@Param("username") String username);

    /**
     * 根据ID查询用户
     */
    User selectById(@Param("id") Long id);

    /**
     * 新增用户
     */
    int insert(User user);

    /**
     * 修改用户信息
     */
    int update(User user);

    /**
     * 修改密码
     */
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    /**
     * 删除用户的所有业务数据（注销账号时调用）
     */
    int deleteAllUserData(@Param("userId") Long userId);

    /**
     * 根据ID删除用户
     */
    int deleteById(@Param("id") Long id);
}
