package com.office.mapper;

import com.office.entity.SysUser;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 系统用户数据访问接口
 * 提供用户信息的增删改查、登录验证、密码修改等数据库操作方法
 */
public interface SysUserMapper {

    /**
     * 根据用户名查询用户信息（用于登录验证）
     * @param username 用户名
     * @return 用户实体对象，不存在则返回null
     */
    SysUser selectByUsername(String username);

    /**
     * 条件查询用户列表
     * @param username 用户名（模糊查询，可为空）
     * @param realName 真实姓名（模糊查询，可为空）
     * @param deptId 所属部门ID（可为空）
     * @param status 用户状态（可为空：0-停用，1-正常）
     * @return 符合条件的用户列表
     */
    List<SysUser> selectList(@Param("username") String username, @Param("realName") String realName,
                             @Param("deptId") Long deptId, @Param("status") Integer status);

    /**
     * 根据主键ID查询用户详情
     * @param id 用户ID
     * @return 用户实体对象，不存在则返回null
     */
    SysUser selectById(Long id);

    /**
     * 新增用户
     * @param user 用户实体对象
     * @return 影响的行数
     */
    int insert(SysUser user);

    /**
     * 更新用户信息
     * @param user 用户实体对象（包含需要更新的字段）
     * @return 影响的行数
     */
    int update(SysUser user);

    /**
     * 根据主键ID删除用户
     * @param id 用户ID
     * @return 影响的行数
     */
    int deleteById(Long id);

    /**
     * 修改用户密码
     * @param id 用户ID
     * @param password 新密码（已加密）
     * @return 影响的行数
     */
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    /**
     * 统计全部用户总数
     * @return 用户总数
     */
    int countAll();
}
