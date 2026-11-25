package com.office.controller;

import com.office.entity.SysRole;
import com.office.service.SysRoleService;
import com.office.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * 角色管理控制器
 * 处理角色的增删改查、菜单分配等操作
 */
@RestController
@RequestMapping("/api/role")
public class SysRoleController {

    @Autowired
    private SysRoleService roleService;

    /** 分页查询角色列表 */
    @GetMapping("/list")
    public Result list(
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(roleService.findPage(roleName, status, pageNum, pageSize));
    }

    /** 获取角色详情 */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(roleService.findById(id));
    }

    /** 新增角色 */
    @PostMapping
    public Result add(@RequestBody SysRole role) {
        roleService.add(role);
        return Result.success("新增成功");
    }

    /** 修改角色 */
    @PutMapping
    public Result update(@RequestBody SysRole role) {
        roleService.update(role);
        return Result.success("修改成功");
    }

    /** 删除角色 */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        roleService.delete(id);
        return Result.success("删除成功");
    }

    /** 获取所有启用的角色 */
    @GetMapping("/all")
    public Result all() {
        return Result.success(roleService.findAll());
    }

    /** 为角色分配菜单 */
    @SuppressWarnings("unchecked")
    @PostMapping("/assignMenus")
    public Result assignMenus(@RequestBody Map<String, Object> params) {
        Long roleId = Long.valueOf(params.get("roleId").toString());
        List<Long> menuIds = (List<Long>) params.get("menuIds");
        roleService.assignMenus(roleId, menuIds);
        return Result.success("菜单分配成功");
    }

    /** 获取角色已分配的菜单ID列表 */
    @GetMapping("/menuIds/{roleId}")
    public Result getMenuIds(@PathVariable Long roleId) {
        return Result.success(roleService.getMenuIdsByRoleId(roleId));
    }
}
