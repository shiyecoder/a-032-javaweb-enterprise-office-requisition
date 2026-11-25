package com.office.controller;

import com.office.entity.SysMenu;
import com.office.entity.SysUser;
import com.office.service.SysMenuService;
import com.office.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;

/**
 * 菜单管理控制器
 * 处理菜单的增删改查、树形结构等操作
 */
@RestController
@RequestMapping("/api/menu")
public class SysMenuController {

    @Autowired
    private SysMenuService menuService;

    /** 获取所有菜单(平铺) */
    @GetMapping("/list")
    public Result list() {
        return Result.success(menuService.findAll());
    }

    /** 获取菜单树（全部，菜单管理页面用） */
    @GetMapping("/tree")
    public Result tree() {
        return Result.success(menuService.findTree());
    }

    /** 获取当前登录用户的菜单树（按权限过滤） */
    @GetMapping("/userTree")
    public Result userTree(HttpSession session) {
        SysUser user = (SysUser) session.getAttribute("loginUser");
        if (user == null) {
            return Result.error(401, "未登录");
        }
        return Result.success(menuService.findMenusByUserId(user.getId()));
    }

    /** 获取菜单详情 */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(menuService.findById(id));
    }

    /** 新增菜单 */
    @PostMapping
    public Result add(@RequestBody SysMenu menu) {
        menuService.add(menu);
        return Result.success("新增成功");
    }

    /** 修改菜单 */
    @PutMapping
    public Result update(@RequestBody SysMenu menu) {
        menuService.update(menu);
        return Result.success("修改成功");
    }

    /** 删除菜单 */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        menuService.delete(id);
        return Result.success("删除成功");
    }
}
