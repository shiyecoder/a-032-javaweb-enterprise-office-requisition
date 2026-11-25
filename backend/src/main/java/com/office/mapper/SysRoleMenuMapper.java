package com.office.mapper;

import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 角色菜单关联数据访问接口
 * 提供角色与菜单之间多对多关系的数据库操作方法，用于实现权限管理
 */
public interface SysRoleMenuMapper {

    /**
     * 根据角色ID删除该角色的所有菜单关联记录
     * 通常在为角色重新分配菜单权限前调用，先清除旧的关联关系
     * @param roleId 角色ID
     * @return 影响的行数
     */
    int deleteByRoleId(Long roleId);

    /**
     * 批量插入角色菜单关联记录
     * 为指定角色批量绑定多个菜单权限
     * @param roleId 角色ID
     * @param menuIds 菜单ID列表
     * @return 影响的行数
     */
    int batchInsert(@Param("roleId") Long roleId, @Param("menuIds") List<Long> menuIds);

    /**
     * 根据角色ID查询该角色关联的所有菜单ID列表
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    List<Long> selectMenuIdsByRoleId(Long roleId);
}
