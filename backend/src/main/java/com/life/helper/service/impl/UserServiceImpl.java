package com.life.helper.service.impl;

import com.life.helper.common.BusinessException;
import com.life.helper.entity.User;
import com.life.helper.mapper.UserMapper;
import com.life.helper.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户管理服务实现类
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public User register(User user) {
        if (user.getUsername() == null || user.getUsername().isEmpty()) {
            throw new BusinessException("用户名不能为空");
        }
        if (user.getUsername().length() > 15) {
            throw new BusinessException("用户名长度不能超过15位");
        }
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            throw new BusinessException("密码不能为空");
        }
        if (user.getPassword().length() < 6) {
            throw new BusinessException("密码长度不能少于6位");
        }

        if (existsByUsername(user.getUsername())) {
            throw new BusinessException("用户名已存在");
        }

        user.setPassword(encryptPassword(user.getPassword()));
        user.setStatus(1);
        if (user.getNickname() == null || user.getNickname().isEmpty()) {
            user.setNickname(user.getUsername());
        }

        userMapper.insert(user);
        User result = userMapper.selectById(user.getId());
        result.setPassword(null);
        return result;
    }

    @Override
    public Map<String, Object> login(String username, String password) {
        if (username == null || username.isEmpty()) {
            throw new BusinessException("用户名不能为空");
        }
        if (password == null || password.isEmpty()) {
            throw new BusinessException("密码不能为空");
        }

        User user = userMapper.selectByUsername(username);
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        String encryptedPassword = encryptPassword(password);
        if (!encryptedPassword.equals(user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        Map<String, Object> result = new HashMap<>();
        user.setPassword(null);
        result.put("user", user);
        result.put("token", generateToken(user.getId(), user.getUsername()));
        return result;
    }

    @Override
    public boolean existsByUsername(String username) {
        return userMapper.selectByUsername(username) != null;
    }

    @Override
    public User getUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setPassword(null);
        return user;
    }

    @Override
    public User updateUser(User user) {
        if (user.getId() == null) {
            throw new BusinessException("ID不能为空");
        }

        User existing = userMapper.selectById(user.getId());
        if (existing == null) {
            throw new BusinessException("用户不存在");
        }

        userMapper.update(user);
        User result = userMapper.selectById(user.getId());
        result.setPassword(null);
        return result;
    }

    @Override
    public void updatePassword(Long id, String oldPassword, String newPassword) {
        if (id == null) {
            throw new BusinessException("ID不能为空");
        }
        if (oldPassword == null || oldPassword.isEmpty()) {
            throw new BusinessException("旧密码不能为空");
        }
        if (newPassword == null || newPassword.isEmpty()) {
            throw new BusinessException("新密码不能为空");
        }
        if (newPassword.length() < 6) {
            throw new BusinessException("密码长度不能少于6位");
        }

        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        String encryptedOldPassword = encryptPassword(oldPassword);
        if (!encryptedOldPassword.equals(user.getPassword())) {
            throw new BusinessException("旧密码不正确");
        }

        userMapper.updatePassword(id, encryptPassword(newPassword));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAccount(Long id, String password) {
        if (id == null) {
            throw new BusinessException("ID不能为空");
        }
        if (password == null || password.isEmpty()) {
            throw new BusinessException("密码不能为空");
        }

        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        String encryptedPassword = encryptPassword(password);
        if (!encryptedPassword.equals(user.getPassword())) {
            throw new BusinessException("密码不正确，无法注销账号");
        }

        userMapper.deleteAllUserData(id);
        userMapper.deleteById(id);
    }

    /**
     * MD5加密密码
     */
    private String encryptPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            md.update(password.getBytes());
            String result = new BigInteger(1, md.digest()).toString(16);
            while (result.length() < 32) {
                result = "0" + result;
            }
            return result;
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5加密失败", e);
        }
    }

    /**
     * 生成简单的token
     */
    private String generateToken(Long id, String username) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            String raw = id + ":" + username + ":" + System.currentTimeMillis();
            md.update(raw.getBytes());
            String result = new BigInteger(1, md.digest()).toString(16);
            while (result.length() < 32) {
                result = "0" + result;
            }
            return result;
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Token生成失败", e);
        }
    }
}
