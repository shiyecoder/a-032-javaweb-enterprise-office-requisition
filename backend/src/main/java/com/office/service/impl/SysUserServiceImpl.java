package com.office.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.office.entity.SysMenu;
import com.office.entity.SysRole;
import com.office.entity.SysUser;
import com.office.mapper.SysMenuMapper;
import com.office.mapper.SysRoleMapper;
import com.office.mapper.SysUserMapper;
import com.office.mapper.SysUserRoleMapper;
import com.office.service.SysUserService;
import com.office.util.MD5Util;
import com.office.util.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

/**
 * 系统用户管理服务实现类
 * 实现用户登录认证、用户管理、角色分配等核心业务逻辑
 *
 * @author office
 */
@Service
public class SysUserServiceImpl implements SysUserService {

    /** 注入用户数据访问层Mapper */
    @Autowired
    private SysUserMapper userMapper;

    /** 注入角色数据访问层Mapper */
    @Autowired
    private SysRoleMapper roleMapper;

    /** 注入菜单数据访问层Mapper */
    @Autowired
    private SysMenuMapper menuMapper;

    /** 注入用户-角色关联关系数据访问层Mapper */
    @Autowired
    private SysUserRoleMapper userRoleMapper;

    /**
     * 用户登录验证
     * 登录流程：
     * 1. 根据用户名查询用户信息
     * 2. 校验密码是否正确（MD5加密后比对）
     * 3. 校验用户状态是否为启用（status=1）
     * 4. 加载用户的角色列表和菜单权限列表
     * 5. 清空密码字段后返回用户信息
     *
     * @param username 用户名
     * @param password 明文密码
     * @return 认证成功返回用户对象，失败返回null
     */
    @Override
    public SysUser login(String username, String password) {
        // 根据用户名从数据库查询用户信息
        SysUser user = userMapper.selectByUsername(username);
        if (user == null) {
            // 用户不存在，返回null
            return null;
        }
        // 将输入的明文密码进行MD5加密
        String encryptPwd = MD5Util.md5(password);
        // 比对加密后的密码与数据库中存储的密码
        if (!encryptPwd.equals(user.getPassword())) {
            // 密码不匹配，返回null
            return null;
        }
        // 检查用户账号状态，status=1表示启用
        if (user.getStatus() != 1) {
            // 账号已被禁用，返回null
            return null;
        }
        // 根据用户ID加载该用户拥有的所有角色信息
        List<SysRole> roles = roleMapper.selectRolesByUserId(user.getId());
        user.setRoles(roles);
        // 根据用户ID加载该用户拥有的所有菜单权限信息
        List<SysMenu> menus = menuMapper.selectMenusByUserId(user.getId());
        user.setMenus(menus);
        // 安全考虑：不返回密码信息给前端
        user.setPassword(null);
        return user;
    }

    /**
     * 用户注册
     * 注册流程：
     * 1. 对用户密码进行MD5加密
     * 2. 设置用户状态为启用
     * 3. 插入用户基本信息
     * 4. 默认分配普通员工角色（角色ID=4）
     * 使用@Transactional确保用户信息和角色关联在同一事务中完成
     *
     * @param user 用户实体对象
     */
    @Override
    @Transactional
    public void register(SysUser user) {
        // 对密码进行MD5加密后存储
        user.setPassword(MD5Util.md5(user.getPassword()));
        // 设置用户状态为启用（1-启用）
        user.setStatus(1);
        // 插入用户基本信息到数据库
        userMapper.insert(user);
        // 为新注册用户默认分配普通员工角色（角色ID为4）
        List<Long> roleIds = new ArrayList<>();
        roleIds.add(4L);
        // 批量插入用户-角色关联记录
        userRoleMapper.batchInsert(user.getId(), roleIds);
    }

    /**
     * 分页查询用户列表
     * 支持按用户名、真实姓名、部门、状态等条件组合筛选
     *
     * @param username 用户名（模糊查询）
     * @param realName 真实姓名（模糊查询）
     * @param deptId   部门ID
     * @param status   用户状态
     * @param pageNum  当前页码
     * @param pageSize 每页条数
     * @return 分页结果对象
     */
    @Override
    public PageResult findPage(String username, String realName, Long deptId, Integer status, int pageNum, int pageSize) {
        // 设置分页参数
        PageHelper.startPage(pageNum, pageSize);
        // 执行条件查询
        List<SysUser> list = userMapper.selectList(username, realName, deptId, status);
        // 包装分页信息
        PageInfo<SysUser> pageInfo = new PageInfo<>(list);
        return new PageResult(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 根据ID查询用户详情
     * 同时加载用户关联的角色ID列表，用于编辑表单回显
     *
     * @param id 用户ID
     * @return 用户实体对象（包含角色ID列表，密码字段置空）
     */
    @Override
    public SysUser findById(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user != null) {
            // 查询用户关联的角色ID列表
            List<Long> roleIds = userRoleMapper.selectRoleIdsByUserId(id);
            user.setRoleIds(roleIds);
            // 安全考虑：不返回密码
            user.setPassword(null);
        }
        return user;
    }

    /**
     * 新增用户
     * 新增用户时设置默认密码为123456（MD5加密后存储）
     * 同时建立用户与角色的关联关系
     *
     * @param user 用户实体对象
     */
    @Override
    @Transactional
    public void add(SysUser user) {
        // 如果管理员填写了密码则使用，未填则默认 123456
        String rawPwd = (user.getPassword() != null && !user.getPassword().isEmpty())
                ? user.getPassword() : "123456";
        user.setPassword(MD5Util.md5(rawPwd));
        // 插入用户基本信息
        userMapper.insert(user);
        // 如果指定了角色，则建立用户-角色关联关系
        if (user.getRoleIds() != null && !user.getRoleIds().isEmpty()) {
            userRoleMapper.batchInsert(user.getId(), user.getRoleIds());
        }
    }

    /**
     * 修改用户信息
     * 更新用户基本信息的同时，重新建立用户与角色的关联关系
     * 先删除原有关联，再批量新增新的关联
     *
     * @param user 用户实体对象
     */
    @Override
    @Transactional
    public void update(SysUser user) {
        // 更新用户基本信息
        userMapper.update(user);
        // 如果传入了角色ID列表，则更新用户-角色关联
        if (user.getRoleIds() != null) {
            // 先删除该用户原有的所有角色关联
            userRoleMapper.deleteByUserId(user.getId());
            // 再批量新增新的角色关联
            if (!user.getRoleIds().isEmpty()) {
                userRoleMapper.batchInsert(user.getId(), user.getRoleIds());
            }
        }
    }

    /**
     * 根据ID删除用户
     * 删除用户时同时删除用户-角色关联关系，确保数据完整性
     *
     * @param id 用户ID
     */
    @Override
    @Transactional
    public void delete(Long id) {
        // 先删除用户-角色关联关系
        userRoleMapper.deleteByUserId(id);
        // 再删除用户基本信息
        userMapper.deleteById(id);
    }

    /**
     * 重置用户密码
     * 将指定用户的密码重置为默认密码123456
     *
     * @param id 用户ID
     */
    @Override
    public void resetPassword(Long id) {
        // 将密码重置为默认密码123456（MD5加密后存储）
        userMapper.updatePassword(id, MD5Util.md5("123456"));
    }

    /**
     * 为用户分配角色
     * 先清除用户原有的所有角色关联，再批量新增新的角色关联
     *
     * @param userId  用户ID
     * @param roleIds 角色ID列表
     */
    @Override
    @Transactional
    public void assignRoles(Long userId, List<Long> roleIds) {
        // 删除用户原有的角色关联
        userRoleMapper.deleteByUserId(userId);
        // 如果角色列表不为空，则批量新增角色关联
        if (roleIds != null && !roleIds.isEmpty()) {
            userRoleMapper.batchInsert(userId, roleIds);
        }
    }

    /**
     * 根据用户名查询用户
     * 用于用户名唯一性校验等场景
     *
     * @param username 用户名
     * @return 用户实体对象
     */
    @Override
    public SysUser findByUsername(String username) {
        return userMapper.selectByUsername(username);
    }
}
