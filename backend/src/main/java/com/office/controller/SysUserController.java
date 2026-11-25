package com.office.controller;

import com.office.entity.SysUser;
import com.office.service.SysUserService;
import com.office.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * 用户管理控制器
 * 处理用户的增删改查、角色分配等操作
 */
@RestController
@RequestMapping("/api/user")
public class SysUserController {

    @Autowired
    private SysUserService userService;

    /** 分页查询用户列表 */
    @GetMapping("/list")
    public Result list(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(userService.findPage(username, realName, deptId, status, pageNum, pageSize));
    }

    /** 获取用户详情 */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(userService.findById(id));
    }

    /** 新增用户 */
    @PostMapping
    public Result add(@RequestBody SysUser user) {
        if (userService.findByUsername(user.getUsername()) != null) {
            return Result.error("用户名已存在");
        }
        userService.add(user);
        return Result.success("新增成功");
    }

    /** 修改用户 */
    @PutMapping
    public Result update(@RequestBody SysUser user) {
        userService.update(user);
        return Result.success("修改成功");
    }

    /** 删除用户 */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        userService.delete(id);
        return Result.success("删除成功");
    }

    /** 重置密码(重置为123456) */
    @PutMapping("/resetPwd/{id}")
    public Result resetPassword(@PathVariable Long id) {
        userService.resetPassword(id);
        return Result.success("密码已重置为123456");
    }

    /** 为用户分配角色 */
    @SuppressWarnings("unchecked")
    @PostMapping("/assignRoles")
    public Result assignRoles(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        List<Long> roleIds = (List<Long>) params.get("roleIds");
        userService.assignRoles(userId, roleIds);
        return Result.success("角色分配成功");
    }
}
