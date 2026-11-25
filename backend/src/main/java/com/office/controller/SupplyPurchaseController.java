package com.office.controller;

import com.office.entity.SupplyPurchase;
import com.office.entity.SysUser;
import com.office.service.SupplyPurchaseService;
import com.office.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpSession;
import java.util.Map;

/**
 * 采购管理控制器
 * 处理办公用品的采购申请、审批、入库等操作
 */
@RestController
@RequestMapping("/api/purchase")
public class SupplyPurchaseController {

    @Autowired
    private SupplyPurchaseService purchaseService;

    /** 分页查询采购列表 */
    @GetMapping("/list")
    public Result list(
            @RequestParam(required = false) String supplyName,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(purchaseService.findPage(supplyName, status, pageNum, pageSize));
    }

    /** 获取采购详情 */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(purchaseService.findById(id));
    }

    /** 提交采购申请 */
    @PostMapping
    public Result add(@RequestBody SupplyPurchase purchase, HttpSession session) {
        SysUser user = (SysUser) session.getAttribute("loginUser");
        if (user == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        // 强制以当前登录用户为采购申请人，忽略前端传入的 userId
        purchase.setUserId(user.getId());
        purchaseService.add(purchase);
        return Result.success("采购申请提交成功");
    }

    /** 修改采购信息 */
    @PutMapping
    public Result update(@RequestBody SupplyPurchase purchase) {
        purchaseService.update(purchase);
        return Result.success("修改成功");
    }

    /** 删除采购记录 */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        purchaseService.delete(id);
        return Result.success("删除成功");
    }

    /** 审批采购 */
    @PostMapping("/approve")
    public Result approve(@RequestBody Map<String, Object> params, HttpSession session) {
        SysUser user = (SysUser) session.getAttribute("loginUser");
        if (user == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        Long id = Long.valueOf(params.get("id").toString());
        Integer purchaseStatus = Integer.valueOf(params.get("status").toString());
        String approveRemark = params.get("approveRemark") != null ? params.get("approveRemark").toString() : "";
        // 自审拦截：不能审批自己提交的采购申请
        SupplyPurchase existed = purchaseService.findById(id);
        if (existed != null && existed.getUserId() != null && existed.getUserId().equals(user.getId())) {
            return Result.error("不能审批自己提交的采购申请，请由其他管理员审批");
        }
        purchaseService.approve(id, user.getId(), purchaseStatus, approveRemark);
        return Result.success("审批完成");
    }

    /** 确认入库 */
    @PostMapping("/storage/{id}")
    public Result storage(@PathVariable Long id, HttpSession session) {
        SysUser user = (SysUser) session.getAttribute("loginUser");
        if (user == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        // 自审拦截：不能确认自己提交的采购入库
        SupplyPurchase existed = purchaseService.findById(id);
        if (existed != null && existed.getUserId() != null && existed.getUserId().equals(user.getId())) {
            return Result.error("不能确认自己提交的采购入库，请由其他管理员确认");
        }
        purchaseService.storage(id);
        return Result.success("入库成功");
    }
}
