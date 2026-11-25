package com.office.mapper;

import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 用户角色关联数据访问接口
 * 提供用户与角色之间多对多关系的数据库操作方法
 */
public interface SysUserRoleMapper {

    /**
     * 根据用户ID删除该用户的所有角色关联记录
     * 通常在为用户重新分配角色前调用，先清除旧的关联关系
     * @param userId 用户ID
     * @return 影响的行数
     */
    int deleteByUserId(Long userId);

    /**
     * 批量插入用户角色关联记录
     * 为指定用户批量绑定多个角色
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     * @return 影响的行数
     */
    int batchInsert(@Param("userId") Long userId, @Param("roleIds") List<Long> roleIds);

    /**
     * 根据用户ID查询该用户关联的所有角色ID列表
     * @param userId 用户ID
     * @return 角色ID列表
     */
    List<Long> selectRoleIdsByUserId(Long userId);
}
