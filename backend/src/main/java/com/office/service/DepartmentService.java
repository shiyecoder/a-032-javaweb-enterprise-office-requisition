package com.office.service;

import com.office.entity.Department;
import com.office.util.PageResult;
import java.util.List;

/**
 * 部门管理服务接口
 * 提供部门的增删改查、分页查询等业务操作
 *
 * @author office
 */
public interface DepartmentService {

    /**
     * 分页查询部门列表
     *
     * @param deptName 部门名称（模糊查询条件，可为空）
     * @param status   部门状态（0-禁用，1-启用，可为空表示查询全部）
     * @param pageNum  当前页码
     * @param pageSize 每页显示条数
     * @return 分页结果对象，包含数据列表和分页信息
     */
    PageResult findPage(String deptName, Integer status, int pageNum, int pageSize);

    /**
     * 根据ID查询部门详情
     *
     * @param id 部门ID
     * @return 部门实体对象，若不存在返回null
     */
    Department findById(Long id);

    /**
     * 新增部门
     *
     * @param department 部门实体对象（包含部门名称、排序号、状态等信息）
     */
    void add(Department department);

    /**
     * 修改部门信息
     *
     * @param department 部门实体对象（包含需要更新的字段）
     */
    void update(Department department);

    /**
     * 根据ID删除部门
     *
     * @param id 部门ID
     */
    void delete(Long id);

    /**
     * 查询所有启用状态的部门列表
     * 通常用于下拉选择框等场景
     *
     * @return 所有部门列表
     */
    List<Department> findAll();
}
