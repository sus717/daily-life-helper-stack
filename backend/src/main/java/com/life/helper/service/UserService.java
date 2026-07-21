package com.life.helper.service;

import com.life.helper.entity.User;

import java.util.Map;

/**
 * 用户管理服务接口
 */
public interface UserService {

    /**
     * 用户注册
     */
    User register(User user);

    /**
     * 用户登录
     */
    Map<String, Object> login(String username, String password);

    /**
     * 检查用户名是否已存在
     */
    boolean existsByUsername(String username);

    /**
     * 根据ID获取用户信息
     */
    User getUserById(Long id);

    /**
     * 修改用户信息
     */
    User updateUser(User user);

    /**
     * 修改密码
     */
    void updatePassword(Long id, String oldPassword, String newPassword);

    /**
     * 注销账号（彻底删除账号及所有相关数据）
     */
    void deleteAccount(Long id, String password);
}
