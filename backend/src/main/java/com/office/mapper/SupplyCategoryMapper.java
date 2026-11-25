package com.office.mapper;

import com.office.entity.SupplyCategory;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 办公用品分类数据访问接口
 * 提供办公用品分类信息的增删改查等数据库操作方法
 */
public interface SupplyCategoryMapper {

    /**
     * 条件查询分类列表
     * @param categoryName 分类名称（模糊查询，可为空）
     * @param status 分类状态（可为空：0-停用，1-正常）
     * @return 符合条件的分类列表
     */
    List<SupplyCategory> selectList(@Param("categoryName") String categoryName, @Param("status") Integer status);

    /**
     * 根据主键ID查询分类详情
     * @param id 分类ID
     * @return 分类实体对象，不存在则返回null
     */
    SupplyCategory selectById(Long id);

    /**
     * 新增分类
     * @param category 分类实体对象
     * @return 影响的行数
     */
    int insert(SupplyCategory category);

    /**
     * 更新分类信息
     * @param category 分类实体对象（包含需要更新的字段）
     * @return 影响的行数
     */
    int update(SupplyCategory category);

    /**
     * 根据主键ID删除分类
     * @param id 分类ID
     * @return 影响的行数
     */
    int deleteById(Long id);

    /**
     * 查询全部分类列表（不带条件，用于下拉选择等场景）
     * @return 全部分类列表
     */
    List<SupplyCategory> selectAll();
}
