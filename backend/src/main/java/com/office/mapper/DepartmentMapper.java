package com.office.mapper;

import com.office.entity.Department;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 部门数据访问接口
 * 提供部门信息的增删改查等数据库操作方法
 */
public interface DepartmentMapper {

    /**
     * 条件查询部门列表
     * @param deptName 部门名称（模糊查询，可为空）
     * @param status 部门状态（可为空：0-停用，1-正常）
     * @return 符合条件的部门列表
     */
    List<Department> selectList(@Param("deptName") String deptName, @Param("status") Integer status);

    /**
     * 根据主键ID查询部门详情
     * @param id 部门ID
     * @return 部门实体对象，不存在则返回null
     */
    Department selectById(Long id);

    /**
     * 新增部门
     * @param department 部门实体对象
     * @return 影响的行数
     */
    int insert(Department department);

    /**
     * 更新部门信息
     * @param department 部门实体对象（包含需要更新的字段）
     * @return 影响的行数
     */
    int update(Department department);

    /**
     * 根据主键ID删除部门
     * @param id 部门ID
     * @return 影响的行数
     */
    int deleteById(Long id);

    /**
     * 查询全部部门列表（不带条件，用于下拉选择等场景）
     * @return 全部部门列表
     */
    List<Department> selectAll();
}
