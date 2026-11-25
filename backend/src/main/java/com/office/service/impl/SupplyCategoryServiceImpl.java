package com.office.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.office.entity.SupplyCategory;
import com.office.mapper.SupplyCategoryMapper;
import com.office.service.SupplyCategoryService;
import com.office.util.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * 办公用品分类管理服务实现类
 * 实现用品分类的增删改查、分页查询等业务逻辑
 *
 * @author office
 */
@Service
public class SupplyCategoryServiceImpl implements SupplyCategoryService {

    /** 注入用品分类数据访问层Mapper */
    @Autowired
    private SupplyCategoryMapper categoryMapper;

    /**
     * 分页查询用品分类列表
     * 使用PageHelper实现物理分页，支持按分类名称和状态筛选
     *
     * @param categoryName 分类名称（模糊查询）
     * @param status       分类状态
     * @param pageNum      当前页码
     * @param pageSize     每页条数
     * @return 分页结果对象
     */
    @Override
    public PageResult findPage(String categoryName, Integer status, int pageNum, int pageSize) {
        // 设置分页参数，PageHelper会自动拦截下一条查询SQL
        PageHelper.startPage(pageNum, pageSize);
        // 执行条件查询
        List<SupplyCategory> list = categoryMapper.selectList(categoryName, status);
        // 包装分页信息
        PageInfo<SupplyCategory> pageInfo = new PageInfo<>(list);
        return new PageResult(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 根据ID查询分类详情
     *
     * @param id 分类ID
     * @return 分类实体对象
     */
    @Override
    public SupplyCategory findById(Long id) {
        return categoryMapper.selectById(id);
    }

    /**
     * 新增用品分类
     *
     * @param category 分类实体对象
     */
    @Override
    public void add(SupplyCategory category) {
        categoryMapper.insert(category);
    }

    /**
     * 修改用品分类信息
     *
     * @param category 分类实体对象
     */
    @Override
    public void update(SupplyCategory category) {
        categoryMapper.update(category);
    }

    /**
     * 根据ID删除用品分类
     *
     * @param id 分类ID
     */
    @Override
    public void delete(Long id) {
        categoryMapper.deleteById(id);
    }

    /**
     * 查询所有用品分类
     * 用于前端下拉选择框数据加载
     *
     * @return 所有分类列表
     */
    @Override
    public List<SupplyCategory> findAll() {
        return categoryMapper.selectAll();
    }
}
