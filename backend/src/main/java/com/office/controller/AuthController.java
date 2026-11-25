package com.office.controller;

import com.office.entity.SysUser;
import com.office.service.SysUserService;
import com.office.util.MD5Util;
import com.office.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpSession;
import java.util.Map;

/**
 * 认证控制器
 * 处理用户登录、注册、退出等操作
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private SysUserService userService;

    /**
     * 用户登录
     * @param user 包含用户名和密码
     * @param session HTTP会话
     * @return 登录结果，成功返回用户信息
     */
    @PostMapping("/login")
    public Result login(@RequestBody SysUser user, HttpSession session) {
        SysUser loginUser = userService.login(user.getUsername(), user.getPassword());
        if (loginUser == null) {
            return Result.error("用户名或密码错误");
        }
        session.setAttribute("loginUser", loginUser);
        return Result.success("登录成功", loginUser);
    }

    /**
     * 用户注册
     * @param user 注册用户信息
     * @return 注册结果
     */
    @PostMapping("/register")
    public Result register(@RequestBody SysUser user) {
        // 检查用户名是否已存在
        if (userService.findByUsername(user.getUsername()) != null) {
            return Result.error("用户名已存在");
        }
        userService.register(user);
        return Result.success("注册成功");
    }

    /**
     * 退出登录
     * @param session HTTP会话
     * @return 退出结果
     */
    @PostMapping("/logout")
    public Result logout(HttpSession session) {
        session.invalidate();
        return Result.success("退出成功");
    }

    /**
     * 获取当前登录用户信息
     * @param session HTTP会话
     * @return 用户信息
     */
    @GetMapping("/info")
    public Result getInfo(HttpSession session) {
        SysUser user = (SysUser) session.getAttribute("loginUser");
        if (user == null) {
            return Result.error(401, "未登录");
        }
        return Result.success(user);
    }

    /**
     * 修改密码
     * @param params 包含oldPassword和newPassword
     * @param session HTTP会话
     * @return 修改结果
     */
    @PutMapping("/changePwd")
    public Result changePwd(@RequestBody Map<String, String> params, HttpSession session) {
        SysUser user = (SysUser) session.getAttribute("loginUser");
        if (user == null) {
            return Result.error(401, "未登录");
        }
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        // 验证原密码
        SysUser dbUser = userService.findById(user.getId());
        if (dbUser == null) {
            return Result.error("用户不存在");
        }
        if (!dbUser.getPassword().equals(MD5Util.md5(oldPassword))) {
            return Result.error("原密码错误");
        }
        // 更新密码
        dbUser.setPassword(MD5Util.md5(newPassword));
        userService.update(dbUser);
        session.invalidate();
        return Result.success("密码修改成功");
    }
}
