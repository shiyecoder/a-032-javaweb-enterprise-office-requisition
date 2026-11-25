package com.office.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.office.entity.Department;
import com.office.mapper.DepartmentMapper;
import com.office.service.DepartmentService;
import com.office.util.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * 部门管理服务实现类
 * 实现部门的增删改查、分页查询等业务逻辑
 *
 * @author office
 */
@Service
public class DepartmentServiceImpl implements DepartmentService {

    /** 注入部门数据访问层Mapper */
    @Autowired
    private DepartmentMapper departmentMapper;

    /**
     * 分页查询部门列表
     * 使用PageHelper插件实现物理分页，支持按部门名称和状态进行筛选
     *
     * @param deptName 部门名称（模糊查询条件，可为空）
     * @param status   部门状态（0-禁用，1-启用，可为空表示查询全部）
     * @param pageNum  当前页码
     * @param pageSize 每页显示条数
     * @return 分页结果对象
     */
    @Override
    public PageResult findPage(String deptName, Integer status, int pageNum, int pageSize) {
        // 使用PageHelper设置分页参数，会自动拦截下一条SQL语句进行分页
        PageHelper.startPage(pageNum, pageSize);
        // 执行查询，PageHelper会自动在SQL中添加LIMIT子句
        List<Department> list = departmentMapper.selectList(deptName, status);
        // 使用PageInfo包装查询结果，获取分页相关的详细信息
        PageInfo<Department> pageInfo = new PageInfo<>(list);
        // 封装为统一的分页结果对象返回
        return new PageResult(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 根据ID查询部门详情
     *
     * @param id 部门ID
     * @return 部门实体对象
     */
    @Override
    public Department findById(Long id) {
        return departmentMapper.selectById(id);
    }

    /**
     * 新增部门
     * 将部门信息插入数据库
     *
     * @param department 部门实体对象
     */
    @Override
    public void add(Department department) {
        departmentMapper.insert(department);
    }

    /**
     * 修改部门信息
     * 根据部门ID更新部门的相关字段
     *
     * @param department 部门实体对象
     */
    @Override
    public void update(Department department) {
        departmentMapper.update(department);
    }

    /**
     * 根据ID删除部门
     * 注意：删除前应确保该部门下没有关联的用户
     *
     * @param id 部门ID
     */
    @Override
    public void delete(Long id) {
        departmentMapper.deleteById(id);
    }

    /**
     * 查询所有部门列表
     * 一般用于前端下拉选择框数据加载
     *
     * @return 所有部门列表
     */
    @Override
    public List<Department> findAll() {
        return departmentMapper.selectAll();
    }
}
