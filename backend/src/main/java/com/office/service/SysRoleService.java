package com.office.service;

import com.office.entity.SysRole;
import com.office.util.PageResult;
import java.util.List;

/**
 * 系统角色管理服务接口
 * 提供角色的增删改查、分页查询、菜单权限分配等业务操作
 *
 * @author office
 */
public interface SysRoleService {

    /**
     * 分页查询角色列表
     *
     * @param roleName 角色名称（模糊查询条件，可为空）
     * @param status   角色状态（0-禁用，1-启用，可为空）
     * @param pageNum  当前页码
     * @param pageSize 每页显示条数
     * @return 分页结果对象
     */
    PageResult findPage(String roleName, Integer status, int pageNum, int pageSize);

    /**
     * 根据ID查询角色详情
     *
     * @param id 角色ID
     * @return 角色实体对象
     */
    SysRole findById(Long id);

    /**
     * 新增角色
     *
     * @param role 角色实体对象
     */
    void add(SysRole role);

    /**
     * 修改角色信息
     *
     * @param role 角色实体对象
     */
    void update(SysRole role);

    /**
     * 根据ID删除角色
     * 同时删除角色与菜单的关联关系
     *
     * @param id 角色ID
     */
    void delete(Long id);

    /**
     * 查询所有角色列表
     * 通常用于下拉选择框等场景
     *
     * @return 所有角色列表
     */
    List<SysRole> findAll();

    /**
     * 为角色分配菜单权限
     * 先删除角色原有的菜单关联，再批量新增新的关联
     *
     * @param roleId  角色ID
     * @param menuIds 菜单ID列表
     */
    void assignMenus(Long roleId, List<Long> menuIds);

    /**
     * 获取角色关联的菜单ID列表
     * 用于编辑角色权限时回显已有的菜单权限
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    List<Long> getMenuIdsByRoleId(Long roleId);
}
