package com.office.controller;

import com.office.entity.SupplyReturn;
import com.office.entity.SysUser;
import com.office.service.SupplyReturnService;
import com.office.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpSession;

/**
 * 归还管理控制器
 * 处理办公用品的归还申请和确认操作
 */
@RestController
@RequestMapping("/api/return")
public class SupplyReturnController {

    @Autowired
    private SupplyReturnService returnService;

    /** 分页查询归还列表 */
    @GetMapping("/list")
    public Result list(
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String supplyName,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(returnService.findPage(userName, supplyName, status, pageNum, pageSize));
    }

    /** 获取归还详情 */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(returnService.findById(id));
    }

    /** 提交归还申请 */
    @PostMapping
    public Result add(@RequestBody SupplyReturn supplyReturn, HttpSession session) {
        SysUser user = (SysUser) session.getAttribute("loginUser");
        if (user == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        // 强制以当前登录用户为归还人，忽略前端传入的 userId，避免冒用身份
        supplyReturn.setUserId(user.getId());
        returnService.add(supplyReturn);
        return Result.success("归还申请提交成功");
    }

    /** 确认归还 */
    @PostMapping("/confirm/{id}")
    public Result confirm(@PathVariable Long id, HttpSession session) {
        SysUser user = (SysUser) session.getAttribute("loginUser");
        if (user == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        // 自审拦截：不能确认自己提交的归还申请
        SupplyReturn existed = returnService.findById(id);
        if (existed != null && existed.getUserId() != null && existed.getUserId().equals(user.getId())) {
            return Result.error("不能确认自己提交的归还，请由其他管理员确认");
        }
        returnService.confirm(id, user.getId());
        return Result.success("归还确认成功");
    }

    /** 审批归还（通过/拒绝） */
    @PostMapping("/approve")
    public Result approve(@RequestBody SupplyReturn supplyReturn, HttpSession session) {
        SysUser user = (SysUser) session.getAttribute("loginUser");
        if (user != null) {
            supplyReturn.setConfirmUserId(user.getId());
        }
        returnService.confirm(supplyReturn.getId(), supplyReturn.getConfirmUserId());
        return Result.success("审批成功");
    }

    /** 删除归还记录 */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        returnService.deleteById(id);
        return Result.success("删除成功");
    }
}
