package com.office.mapper;

import com.office.entity.SysMenu;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 系统菜单数据访问接口
 * 提供菜单信息的增删改查、树形结构查询以及权限菜单查询等数据库操作方法
 */
public interface SysMenuMapper {

    /**
     * 查询全部菜单列表（用于构建菜单树）
     * @return 全部菜单列表
     */
    List<SysMenu> selectAll();

    /**
     * 根据主键ID查询菜单详情
     * @param id 菜单ID
     * @return 菜单实体对象，不存在则返回null
     */
    SysMenu selectById(Long id);

    /**
     * 新增菜单
     * @param menu 菜单实体对象
     * @return 影响的行数
     */
    int insert(SysMenu menu);

    /**
     * 更新菜单信息
     * @param menu 菜单实体对象（包含需要更新的字段）
     * @return 影响的行数
     */
    int update(SysMenu menu);

    /**
     * 根据主键ID删除菜单
     * @param id 菜单ID
     * @return 影响的行数
     */
    int deleteById(Long id);

    /**
     * 根据角色ID查询该角色拥有的菜单列表
     * @param roleId 角色ID
     * @return 角色关联的菜单列表
     */
    List<SysMenu> selectMenusByRoleId(Long roleId);

    /**
     * 根据用户ID查询该用户拥有的菜单列表（通过用户-角色-菜单关联查询）
     * @param userId 用户ID
     * @return 用户可访问的菜单列表（已去重）
     */
    List<SysMenu> selectMenusByUserId(Long userId);

    /**
     * 统计指定父菜单下的子菜单数量（用于删除前检查是否存在子菜单）
     * @param parentId 父菜单ID
     * @return 子菜单数量
     */
    int countByParentId(Long parentId);
}
