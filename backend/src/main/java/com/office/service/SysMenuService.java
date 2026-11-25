package com.office.service;

import com.office.entity.SysMenu;
import java.util.List;

/**
 * 系统菜单管理服务接口
 * 提供菜单的增删改查、树形结构构建、用户菜单查询等业务操作
 *
 * @author office
 */
public interface SysMenuService {

    /**
     * 查询所有菜单列表（平铺结构）
     *
     * @return 所有菜单列表
     */
    List<SysMenu> findAll();

    /**
     * 查询所有菜单并构建树形结构
     * 将平铺的菜单列表转换为父子层级关系的树形结构
     *
     * @return 树形结构的菜单列表
     */
    List<SysMenu> findTree();

    /**
     * 根据ID查询菜单详情
     *
     * @param id 菜单ID
     * @return 菜单实体对象
     */
    SysMenu findById(Long id);

    /**
     * 新增菜单
     *
     * @param menu 菜单实体对象
     */
    void add(SysMenu menu);

    /**
     * 修改菜单信息
     *
     * @param menu 菜单实体对象
     */
    void update(SysMenu menu);

    /**
     * 根据ID删除菜单
     * 注意：删除前应确保该菜单没有子菜单
     *
     * @param id 菜单ID
     */
    void delete(Long id);

    /**
     * 根据用户ID查询该用户拥有的菜单列表（树形结构）
     * 通过用户-角色-菜单的关联关系获取用户权限对应的菜单
     *
     * @param userId 用户ID
     * @return 用户菜单树形列表
     */
    List<SysMenu> findMenusByUserId(Long userId);

    /**
     * 将平铺的菜单列表构建为树形结构
     * 根据parentId字段建立父子层级关系
     *
     * @param menus 平铺的菜单列表
     * @return 树形结构的菜单列表
     */
    List<SysMenu> buildTree(List<SysMenu> menus);
}
