package com.office.controller;

import com.office.entity.Department;
import com.office.service.DepartmentService;
import com.office.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 部门管理控制器
 * 处理部门的增删改查操作
 */
@RestController
@RequestMapping("/api/department")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    /** 分页查询部门列表 */
    @GetMapping("/list")
    public Result list(
            @RequestParam(required = false) String deptName,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(departmentService.findPage(deptName, status, pageNum, pageSize));
    }

    /** 获取部门详情 */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(departmentService.findById(id));
    }

    /** 新增部门 */
    @PostMapping
    public Result add(@RequestBody Department department) {
        departmentService.add(department);
        return Result.success("新增成功");
    }

    /** 修改部门 */
    @PutMapping
    public Result update(@RequestBody Department department) {
        departmentService.update(department);
        return Result.success("修改成功");
    }

    /** 删除部门 */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        departmentService.delete(id);
        return Result.success("删除成功");
    }

    /** 获取所有启用的部门(下拉框) */
    @GetMapping("/all")
    public Result all() {
        return Result.success(departmentService.findAll());
    }
}
