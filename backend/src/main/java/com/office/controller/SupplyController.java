package com.office.controller;

import com.office.entity.Supply;
import com.office.service.SupplyService;
import com.office.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 办公用品管理控制器
 * 处理办公用品的增删改查、库存预警等操作
 */
@RestController
@RequestMapping("/api/supply")
public class SupplyController {

    @Autowired
    private SupplyService supplyService;

    /** 分页查询用品列表 */
    @GetMapping("/list")
    public Result list(
            @RequestParam(required = false) String supplyName,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(supplyService.findPage(supplyName, categoryId, status, pageNum, pageSize));
    }

    /** 获取用品详情 */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(supplyService.findById(id));
    }

    /** 新增用品 */
    @PostMapping
    public Result add(@RequestBody Supply supply) {
        supplyService.add(supply);
        return Result.success("新增成功");
    }

    /** 修改用品 */
    @PutMapping
    public Result update(@RequestBody Supply supply) {
        supplyService.update(supply);
        return Result.success("修改成功");
    }

    /** 删除用品 */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        supplyService.delete(id);
        return Result.success("删除成功");
    }

    /** 获取所有用品(下拉框) */
    @GetMapping("/all")
    public Result all() {
        return Result.success(supplyService.findAll());
    }

    /** 获取库存预警列表 */
    @GetMapping("/warning")
    public Result warningList() {
        return Result.success(supplyService.findWarningList());
    }
}
