package com.life.helper.controller;

import com.life.helper.common.Result;
import com.life.helper.entity.User;
import com.life.helper.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户管理控制器
 * 接口前缀：/api/user
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<User> register(@RequestBody User user) {
        User result = userService.register(user);
        return Result.success("注册成功", result);
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        Map<String, Object> result = userService.login(username, password);
        return Result.success("登录成功", result);
    }

    /**
     * 用户注销（退出登录）
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success("注销成功", null);
    }

    /**
     * 注销账号（彻底删除账号及所有相关数据）
     */
    @PostMapping("/deleteAccount")
    public Result<Void> deleteAccount(@RequestBody Map<String, Object> params) {
        Long id = ((Number) params.get("id")).longValue();
        String password = (String) params.get("password");
        userService.deleteAccount(id, password);
        return Result.success("账号已注销", null);
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    public Result<User> getUserInfo(@RequestParam Long id) {
        User user = userService.getUserById(id);
        return Result.success(user);
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/update")
    public Result<User> updateUser(@RequestBody User user) {
        User result = userService.updateUser(user);
        return Result.success("更新成功", result);
    }

    /**
     * 修改密码
     */
    @PostMapping("/changePassword")
    public Result<Void> changePassword(@RequestBody Map<String, Object> params) {
        Long id = ((Number) params.get("id")).longValue();
        String oldPassword = (String) params.get("oldPassword");
        String newPassword = (String) params.get("newPassword");
        userService.updatePassword(id, oldPassword, newPassword);
        return Result.success("密码修改成功", null);
    }

    /**
     * 检查用户名是否存在
     */
    @GetMapping("/checkUsername")
    public Result<Boolean> checkUsername(@RequestParam String username) {
        boolean exists = userService.existsByUsername(username);
        return Result.success(!exists);
    }
}
