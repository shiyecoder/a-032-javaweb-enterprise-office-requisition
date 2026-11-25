package com.office.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.office.entity.SysRole;
import com.office.mapper.SysRoleMapper;
import com.office.mapper.SysRoleMenuMapper;
import com.office.service.SysRoleService;
import com.office.util.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * 系统角色管理服务实现类
 * 实现角色的增删改查、菜单权限分配等核心业务逻辑
 *
 * @author office
 */
@Service
public class SysRoleServiceImpl implements SysRoleService {

    /** 注入角色数据访问层Mapper */
    @Autowired
    private SysRoleMapper roleMapper;

    /** 注入角色-菜单关联关系数据访问层Mapper */
    @Autowired
    private SysRoleMenuMapper roleMenuMapper;

    /**
     * 分页查询角色列表
     * 支持按角色名称和状态进行筛选
     *
     * @param roleName 角色名称（模糊查询）
     * @param status   角色状态
     * @param pageNum  当前页码
     * @param pageSize 每页条数
     * @return 分页结果对象
     */
    @Override
    public PageResult findPage(String roleName, Integer status, int pageNum, int pageSize) {
        // 使用PageHelper设置分页参数
        PageHelper.startPage(pageNum, pageSize);
        // 根据条件查询角色列表
        List<SysRole> list = roleMapper.selectList(roleName, status);
        // 包装分页信息
        PageInfo<SysRole> pageInfo = new PageInfo<>(list);
        return new PageResult(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 根据ID查询角色详情
     *
     * @param id 角色ID
     * @return 角色实体对象
     */
    @Override
    public SysRole findById(Long id) {
        return roleMapper.selectById(id);
    }

    /**
     * 新增角色
     *
     * @param role 角色实体对象
     */
    @Override
    public void add(SysRole role) {
        roleMapper.insert(role);
    }

    /**
     * 修改角色信息
     *
     * @param role 角色实体对象
     */
    @Override
    public void update(SysRole role) {
        roleMapper.update(role);
    }

    /**
     * 根据ID删除角色
     * 删除角色时需要同时删除角色与菜单的关联关系，确保数据完整性
     * 使用@Transactional确保删除操作在同一事务中执行
     *
     * @param id 角色ID
     */
    @Override
    @Transactional
    public void delete(Long id) {
        // 先删除角色-菜单关联关系
        roleMenuMapper.deleteByRoleId(id);
        // 再删除角色信息
        roleMapper.deleteById(id);
    }

    /**
     * 查询所有启用状态的角色列表
     * 一般用于前端下拉选择框数据加载
     *
     * @return 所有角色列表
     */
    @Override
    public List<SysRole> findAll() {
        return roleMapper.selectAll();
    }

    /**
     * 为角色分配菜单权限
     * 分配流程：
     * 1. 先删除角色原有的所有菜单关联记录
     * 2. 再批量新增新的菜单关联记录
     * 使用@Transactional确保操作的原子性
     *
     * @param roleId  角色ID
     * @param menuIds 菜单ID列表
     */
    @Override
    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        // 先清除角色原有的菜单权限关联
        roleMenuMapper.deleteByRoleId(roleId);
        // 如果新的菜单ID列表不为空，则批量新增关联
        if (menuIds != null && !menuIds.isEmpty()) {
            roleMenuMapper.batchInsert(roleId, menuIds);
        }
    }

    /**
     * 获取角色关联的菜单ID列表
     * 用于角色权限编辑时回显已分配的菜单
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    @Override
    public List<Long> getMenuIdsByRoleId(Long roleId) {
        return roleMenuMapper.selectMenuIdsByRoleId(roleId);
    }
}
