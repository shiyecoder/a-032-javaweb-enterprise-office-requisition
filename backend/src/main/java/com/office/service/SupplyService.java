package com.office.service;

import com.office.entity.Supply;
import com.office.util.PageResult;
import java.util.List;
import java.util.Map;

/**
 * 办公用品管理服务接口
 * 提供办公用品的增删改查、分页查询、库存预警、统计分析等业务操作
 *
 * @author office
 */
public interface SupplyService {

    /**
     * 分页查询办公用品列表
     *
     * @param supplyName 用品名称（模糊查询条件，可为空）
     * @param categoryId 用品分类ID（精确查询条件，可为空）
     * @param status     用品状态（0-禁用，1-启用，可为空）
     * @param pageNum    当前页码
     * @param pageSize   每页显示条数
     * @return 分页结果对象
     */
    PageResult findPage(String supplyName, Long categoryId, Integer status, int pageNum, int pageSize);

    /**
     * 根据ID查询用品详情
     *
     * @param id 用品ID
     * @return 用品实体对象
     */
    Supply findById(Long id);

    /**
     * 新增办公用品
     *
     * @param supply 用品实体对象
     */
    void add(Supply supply);

    /**
     * 修改办公用品信息
     *
     * @param supply 用品实体对象
     */
    void update(Supply supply);

    /**
     * 根据ID删除办公用品
     *
     * @param id 用品ID
     */
    void delete(Long id);

    /**
     * 查询所有办公用品列表
     * 通常用于下拉选择框等场景
     *
     * @return 所有用品列表
     */
    List<Supply> findAll();

    /**
     * 查询库存预警用品列表
     * 当用品库存数量低于预警阈值时，将出现在预警列表中
     *
     * @return 库存预警用品列表
     */
    List<Supply> findWarningList();

    /**
     * 获取库存数量前10的用品（柱状图/条形图数据）
     * 用于仪表盘数据统计展示
     *
     * @return 用品名称和库存数量的Map列表
     */
    List<Map<String, Object>> getStockTop10();

    /**
     * 按分类统计库存信息（饼图数据）
     * 用于仪表盘数据统计展示
     *
     * @return 分类名称和库存数量的Map列表
     */
    List<Map<String, Object>> getCategoryStock();
}
