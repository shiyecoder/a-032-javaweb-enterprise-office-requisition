package com.office.controller;

import com.office.entity.SupplyCategory;
import com.office.service.SupplyCategoryService;
import com.office.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用品分类管理控制器
 * 处理办公用品分类的增删改查操作
 */
@RestController
@RequestMapping("/api/category")
public class SupplyCategoryController {

    @Autowired
    private SupplyCategoryService categoryService;

    /** 分页查询分类列表 */
    @GetMapping("/list")
    public Result list(
            @RequestParam(required = false) String categoryName,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(categoryService.findPage(categoryName, status, pageNum, pageSize));
    }

    /** 获取分类详情 */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(categoryService.findById(id));
    }

    /** 新增分类 */
    @PostMapping
    public Result add(@RequestBody SupplyCategory category) {
        categoryService.add(category);
        return Result.success("新增成功");
    }

    /** 修改分类 */
    @PutMapping
    public Result update(@RequestBody SupplyCategory category) {
        categoryService.update(category);
        return Result.success("修改成功");
    }

    /** 删除分类 */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.success("删除成功");
    }

    /** 获取所有启用的分类(下拉框) */
    @GetMapping("/all")
    public Result all() {
        return Result.success(categoryService.findAll());
    }
}
