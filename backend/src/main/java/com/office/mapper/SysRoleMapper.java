package com.office.mapper;

import com.office.entity.SysRole;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 系统角色数据访问接口
 * 提供角色信息的增删改查以及用户角色关联查询等数据库操作方法
 */
public interface SysRoleMapper {

    /**
     * 条件查询角色列表
     * @param roleName 角色名称（模糊查询，可为空）
     * @param status 角色状态（可为空：0-停用，1-正常）
     * @return 符合条件的角色列表
     */
    List<SysRole> selectList(@Param("roleName") String roleName, @Param("status") Integer status);

    /**
     * 根据主键ID查询角色详情
     * @param id 角色ID
     * @return 角色实体对象，不存在则返回null
     */
    SysRole selectById(Long id);

    /**
     * 新增角色
     * @param role 角色实体对象
     * @return 影响的行数
     */
    int insert(SysRole role);

    /**
     * 更新角色信息
     * @param role 角色实体对象（包含需要更新的字段）
     * @return 影响的行数
     */
    int update(SysRole role);

    /**
     * 根据主键ID删除角色
     * @param id 角色ID
     * @return 影响的行数
     */
    int deleteById(Long id);

    /**
     * 查询全部角色列表（不带条件，用于下拉选择等场景）
     * @return 全部角色列表
     */
    List<SysRole> selectAll();

    /**
     * 根据用户ID查询该用户所拥有的角色列表
     * @param userId 用户ID
     * @return 用户关联的角色列表
     */
    List<SysRole> selectRolesByUserId(Long userId);
}
