package com.office.service;

import com.office.entity.SupplyCategory;
import com.office.util.PageResult;
import java.util.List;

/**
 * 办公用品分类管理服务接口
 * 提供用品分类的增删改查、分页查询等业务操作
 *
 * @author office
 */
public interface SupplyCategoryService {

    /**
     * 分页查询用品分类列表
     *
     * @param categoryName 分类名称（模糊查询条件，可为空）
     * @param status       分类状态（0-禁用，1-启用，可为空）
     * @param pageNum      当前页码
     * @param pageSize     每页显示条数
     * @return 分页结果对象
     */
    PageResult findPage(String categoryName, Integer status, int pageNum, int pageSize);

    /**
     * 根据ID查询分类详情
     *
     * @param id 分类ID
     * @return 分类实体对象
     */
    SupplyCategory findById(Long id);

    /**
     * 新增用品分类
     *
     * @param category 分类实体对象
     */
    void add(SupplyCategory category);

    /**
     * 修改用品分类信息
     *
     * @param category 分类实体对象
     */
    void update(SupplyCategory category);

    /**
     * 根据ID删除用品分类
     * 注意：删除前应确保该分类下没有关联的办公用品
     *
     * @param id 分类ID
     */
    void delete(Long id);

    /**
     * 查询所有启用状态的用品分类
     * 通常用于下拉选择框等场景
     *
     * @return 所有分类列表
     */
    List<SupplyCategory> findAll();
}
