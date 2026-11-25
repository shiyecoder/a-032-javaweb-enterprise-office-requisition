package com.office.service.impl;

import com.office.entity.SysMenu;
import com.office.mapper.SysMenuMapper;
import com.office.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

/**
 * 系统菜单管理服务实现类
 * 实现菜单的增删改查以及树形结构构建等核心业务逻辑
 * 菜单采用父子层级关系，通过parentId字段关联
 *
 * @author office
 */
@Service
public class SysMenuServiceImpl implements SysMenuService {

    /** 注入菜单数据访问层Mapper */
    @Autowired
    private SysMenuMapper menuMapper;

    /**
     * 查询所有菜单列表（平铺结构）
     * 返回数据库中所有菜单记录，不做树形转换
     *
     * @return 所有菜单列表
     */
    @Override
    public List<SysMenu> findAll() {
        return menuMapper.selectAll();
    }

    /**
     * 查询所有菜单并构建树形结构
     * 先查询所有菜单，再通过buildTree方法转换为树形结构
     *
     * @return 树形结构的菜单列表
     */
    @Override
    public List<SysMenu> findTree() {
        return buildTree(menuMapper.selectAll());
    }

    /**
     * 根据ID查询菜单详情
     *
     * @param id 菜单ID
     * @return 菜单实体对象
     */
    @Override
    public SysMenu findById(Long id) {
        return menuMapper.selectById(id);
    }

    /**
     * 新增菜单
     *
     * @param menu 菜单实体对象
     */
    @Override
    public void add(SysMenu menu) {
        menuMapper.insert(menu);
    }

    /**
     * 修改菜单信息
     *
     * @param menu 菜单实体对象
     */
    @Override
    public void update(SysMenu menu) {
        menuMapper.update(menu);
    }

    /**
     * 根据ID删除菜单
     * 注意：删除前应在Controller层检查是否存在子菜单，此处作为安全兜底直接删除
     *
     * @param id 菜单ID
     */
    @Override
    public void delete(Long id) {
        menuMapper.deleteById(id);
    }

    /**
     * 根据用户ID查询该用户拥有的菜单权限，并构建为树形结构
     * 通过用户->角色->菜单的关联关系获取菜单列表
     *
     * @param userId 用户ID
     * @return 用户菜单树形列表
     */
    @Override
    public List<SysMenu> findMenusByUserId(Long userId) {
        // 从数据库查询用户关联的菜单列表（平铺结构）
        List<SysMenu> menus = menuMapper.selectMenusByUserId(userId);
        // 将平铺的菜单列表构建为树形结构后返回
        return buildTree(menus);
    }

    /**
     * 将平铺的菜单列表构建为树形结构
     * 算法说明：
     * 1. 遍历所有菜单，找出顶级菜单（parentId为null或0的菜单）
     * 2. 对每个顶级菜单，递归查找其子菜单
     * 3. 子菜单继续递归查找下级子菜单，形成完整的树形结构
     *
     * @param menus 平铺的菜单列表
     * @return 树形结构的菜单列表
     */
    @Override
    public List<SysMenu> buildTree(List<SysMenu> menus) {
        // 存放构建好的树形菜单
        List<SysMenu> tree = new ArrayList<>();
        for (SysMenu menu : menus) {
            // 判断是否为顶级菜单（父ID为null或0表示顶级菜单）
            if (menu.getParentId() == null || menu.getParentId() == 0) {
                // 递归设置子菜单
                menu.setChildren(getChildren(menu.getId(), menus));
                // 加入树形结果列表
                tree.add(menu);
            }
        }
        return tree;
    }

    /**
     * 递归获取指定父菜单下的所有子菜单
     * 遍历所有菜单列表，找出parentId等于指定父菜单ID的菜单作为子菜单
     * 对每个子菜单继续递归查找其下级子菜单
     *
     * @param parentId 父菜单ID
     * @param allMenus 所有菜单列表
     * @return 子菜单列表
     */
    private List<SysMenu> getChildren(Long parentId, List<SysMenu> allMenus) {
        List<SysMenu> children = new ArrayList<>();
        for (SysMenu menu : allMenus) {
            // 使用equals方法比较，避免Long类型的==比较陷阱
            if (parentId.equals(menu.getParentId())) {
                // 递归获取当前子菜单的下级子菜单
                menu.setChildren(getChildren(menu.getId(), allMenus));
                children.add(menu);
            }
        }
        return children;
    }
}
