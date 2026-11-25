package com.office.service;

import com.office.entity.SysUser;
import com.office.util.PageResult;
import java.util.List;

/**
 * 系统用户管理服务接口
 * 提供用户登录、注册、增删改查、角色分配等业务操作
 *
 * @author office
 */
public interface SysUserService {

    /**
     * 用户登录验证
     * 根据用户名和密码进行身份认证，同时加载用户的角色和菜单权限信息
     *
     * @param username 用户名
     * @param password 明文密码（方法内部会进行MD5加密后比对）
     * @return 登录成功返回用户对象（包含角色和菜单信息，密码字段置空），登录失败返回null
     */
    SysUser login(String username, String password);

    /**
     * 用户注册
     * 新用户注册时会自动进行密码加密，并分配默认角色
     *
     * @param user 用户实体对象（包含用户名、密码、真实姓名等信息）
     */
    void register(SysUser user);

    /**
     * 分页查询用户列表
     * 支持多条件组合查询
     *
     * @param username 用户名（模糊查询条件，可为空）
     * @param realName 真实姓名（模糊查询条件，可为空）
     * @param deptId   部门ID（精确查询条件，可为空）
     * @param status   用户状态（0-禁用，1-启用，可为空）
     * @param pageNum  当前页码
     * @param pageSize 每页显示条数
     * @return 分页结果对象
     */
    PageResult findPage(String username, String realName, Long deptId, Integer status, int pageNum, int pageSize);

    /**
     * 根据ID查询用户详情
     * 同时加载用户关联的角色ID列表
     *
     * @param id 用户ID
     * @return 用户实体对象（密码字段置空）
     */
    SysUser findById(Long id);

    /**
     * 新增用户
     * 新增时使用默认密码123456，并关联用户角色关系
     *
     * @param user 用户实体对象
     */
    void add(SysUser user);

    /**
     * 修改用户信息
     * 同时更新用户角色关联关系
     *
     * @param user 用户实体对象
     */
    void update(SysUser user);

    /**
     * 根据ID删除用户
     * 同时删除用户关联的角色关系
     *
     * @param id 用户ID
     */
    void delete(Long id);

    /**
     * 重置用户密码
     * 将用户密码重置为默认密码123456
     *
     * @param id 用户ID
     */
    void resetPassword(Long id);

    /**
     * 为用户分配角色
     * 先删除原有角色关联，再批量新增角色关联
     *
     * @param userId  用户ID
     * @param roleIds 角色ID列表
     */
    void assignRoles(Long userId, List<Long> roleIds);

    /**
     * 根据用户名查询用户
     * 通常用于检查用户名是否已存在
     *
     * @param username 用户名
     * @return 用户实体对象，若不存在返回null
     */
    SysUser findByUsername(String username);
}
