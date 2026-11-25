package com.office.mapper;

import com.office.entity.Supply;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 办公用品数据访问接口
 * 提供办公用品信息的增删改查、库存操作、统计分析等数据库操作方法
 */
public interface SupplyMapper {

    /**
     * 条件查询办公用品列表
     * @param supplyName 用品名称（模糊查询，可为空）
     * @param categoryId 所属分类ID（可为空）
     * @param status 用品状态（可为空：0-停用，1-正常）
     * @return 符合条件的办公用品列表
     */
    List<Supply> selectList(@Param("supplyName") String supplyName, @Param("categoryId") Long categoryId,
                            @Param("status") Integer status);

    /**
     * 根据主键ID查询办公用品详情
     * @param id 用品ID
     * @return 用品实体对象，不存在则返回null
     */
    Supply selectById(Long id);

    /**
     * 新增办公用品
     * @param supply 用品实体对象
     * @return 影响的行数
     */
    int insert(Supply supply);

    /**
     * 更新办公用品信息
     * @param supply 用品实体对象（包含需要更新的字段）
     * @return 影响的行数
     */
    int update(Supply supply);

    /**
     * 根据主键ID删除办公用品
     * @param id 用品ID
     * @return 影响的行数
     */
    int deleteById(Long id);

    /**
     * 更新办公用品库存数量
     * 正数表示入库增加库存，负数表示出库减少库存
     * @param id 用品ID
     * @param count 库存变动数量（正数增加，负数减少）
     * @return 影响的行数
     */
    int updateStock(@Param("id") Long id, @Param("count") int count);

    /**
     * 查询全部办公用品列表（不带条件，用于下拉选择等场景）
     * @return 全部用品列表
     */
    List<Supply> selectAll();

    /**
     * 查询库存预警列表
     * 当库存数量低于预警阈值时触发预警
     * @return 库存预警的用品列表
     */
    List<Supply> selectWarningList();

    /**
     * 查询库存数量排名前10的办公用品
     * 用于首页仪表盘统计展示
     * @return 包含用品名称和库存数量的Map列表
     */
    List<Map<String, Object>> selectStockTop10();

    /**
     * 按分类统计库存数量
     * 用于首页仪表盘按分类维度展示库存分布情况
     * @return 包含分类名称和库存总量的Map列表
     */
    List<Map<String, Object>> selectCategoryStock();
}
