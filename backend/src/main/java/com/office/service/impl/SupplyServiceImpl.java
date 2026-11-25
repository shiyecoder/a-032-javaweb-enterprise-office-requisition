package com.office.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.office.entity.Supply;
import com.office.mapper.SupplyMapper;
import com.office.service.SupplyService;
import com.office.util.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

/**
 * 办公用品管理服务实现类
 * 实现办公用品的增删改查、库存预警、统计分析等核心业务逻辑
 *
 * @author office
 */
@Service
public class SupplyServiceImpl implements SupplyService {

    /** 注入办公用品数据访问层Mapper */
    @Autowired
    private SupplyMapper supplyMapper;

    /**
     * 分页查询办公用品列表
     * 支持按用品名称、分类ID和状态进行筛选
     *
     * @param supplyName 用品名称（模糊查询）
     * @param categoryId 分类ID
     * @param status     用品状态
     * @param pageNum    当前页码
     * @param pageSize   每页条数
     * @return 分页结果对象
     */
    @Override
    public PageResult findPage(String supplyName, Long categoryId, Integer status, int pageNum, int pageSize) {
        // 使用PageHelper设置分页参数
        PageHelper.startPage(pageNum, pageSize);
        // 执行多条件查询
        List<Supply> list = supplyMapper.selectList(supplyName, categoryId, status);
        // 包装分页信息
        PageInfo<Supply> pageInfo = new PageInfo<>(list);
        return new PageResult(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 根据ID查询用品详情
     *
     * @param id 用品ID
     * @return 用品实体对象
     */
    @Override
    public Supply findById(Long id) {
        return supplyMapper.selectById(id);
    }

    /**
     * 新增办公用品
     *
     * @param supply 用品实体对象
     */
    @Override
    public void add(Supply supply) {
        supplyMapper.insert(supply);
    }

    /**
     * 修改办公用品信息
     *
     * @param supply 用品实体对象
     */
    @Override
    public void update(Supply supply) {
        supplyMapper.update(supply);
    }

    /**
     * 根据ID删除办公用品
     *
     * @param id 用品ID
     */
    @Override
    public void delete(Long id) {
        supplyMapper.deleteById(id);
    }

    /**
     * 查询所有办公用品列表
     * 用于前端下拉选择框等场景
     *
     * @return 所有用品列表
     */
    @Override
    public List<Supply> findAll() {
        return supplyMapper.selectAll();
    }

    /**
     * 查询库存预警用品列表
     * 查询库存数量低于预警阈值的用品，用于提醒管理员及时采购补货
     *
     * @return 库存预警用品列表
     */
    @Override
    public List<Supply> findWarningList() {
        return supplyMapper.selectWarningList();
    }

    /**
     * 获取库存数量前10的用品
     * 用于仪表盘统计图表（柱状图/条形图）展示
     *
     * @return 用品名称和库存数量的键值对列表
     */
    @Override
    public List<Map<String, Object>> getStockTop10() {
        return supplyMapper.selectStockTop10();
    }

    /**
     * 按分类统计库存信息
     * 用于仪表盘统计图表（饼图）展示各分类的库存占比情况
     *
     * @return 分类名称和库存数量的键值对列表
     */
    @Override
    public List<Map<String, Object>> getCategoryStock() {
        return supplyMapper.selectCategoryStock();
    }
}
