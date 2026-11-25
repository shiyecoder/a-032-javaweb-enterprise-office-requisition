package com.office.controller;

import com.office.entity.SupplyApply;
import com.office.entity.SysUser;
import com.office.service.SupplyApplyService;
import com.office.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpSession;
import java.util.Map;

/**
 * 申领管理控制器
 * 处理办公用品的申领、审批、发放、撤销等操作
 */
@RestController
@RequestMapping("/api/apply")
public class SupplyApplyController {

    @Autowired
    private SupplyApplyService applyService;

    /** 分页查询申领列表 */
    @GetMapping("/list")
    public Result list(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String supplyName,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) Long deptId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(applyService.findPage(userId, supplyName, status, userName, deptId, pageNum, pageSize));
    }

    /** 获取申领详情 */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(applyService.findById(id));
    }

    /** 提交申领 */
    @PostMapping
    public Result add(@RequestBody SupplyApply apply, HttpSession session) {
        SysUser user = (SysUser) session.getAttribute("loginUser");
        if (user == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        // 强制以当前登录用户为申领人，忽略前端传入的 userId，避免冒用身份
        apply.setUserId(user.getId());
        applyService.add(apply);
        return Result.success("申领提交成功");
    }

    /** 审批申领 */
    @PostMapping("/approve")
    public Result approve(@RequestBody Map<String, Object> params, HttpSession session) {
        SysUser user = (SysUser) session.getAttribute("loginUser");
        if (user == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        Long id = Long.valueOf(params.get("id").toString());
        Integer applyStatus = Integer.valueOf(params.get("status").toString());
        String approveRemark = params.get("approveRemark") != null ? params.get("approveRemark").toString() : "";
        // 自审拦截：不能审批自己提交的申领
        SupplyApply existed = applyService.findById(id);
        if (existed != null && existed.getUserId() != null && existed.getUserId().equals(user.getId())) {
            return Result.error("不能审批自己提交的申领，请由其他管理员审批");
        }
        applyService.approve(id, user.getId(), applyStatus, approveRemark);
        return Result.success("审批完成");
    }

    /** 发放用品 */
    @PostMapping("/deliver/{id}")
    public Result deliver(@PathVariable Long id, HttpSession session) {
        SysUser user = (SysUser) session.getAttribute("loginUser");
        if (user == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        // 自审拦截：不能给自己发放（避免一人完成全流程）
        SupplyApply existed = applyService.findById(id);
        if (existed != null && existed.getUserId() != null && existed.getUserId().equals(user.getId())) {
            return Result.error("不能给自己发放用品，请由其他管理员发放");
        }
        applyService.deliver(id, user.getId());
        return Result.success("发放成功");
    }

    /** 撤销申领 */
    @PostMapping("/cancel/{id}")
    public Result cancel(@PathVariable Long id) {
        applyService.cancel(id);
        return Result.success("已撤销");
    }

    /** 获取我已领用的记录(用于归还选择) */
    @GetMapping("/delivered/{userId}")
    public Result delivered(@PathVariable Long userId) {
        return Result.success(applyService.findDeliveredByUserId(userId));
    }
}
