package com.office.controller;

import com.office.entity.Announcement;
import com.office.entity.SysUser;
import com.office.service.AnnouncementService;
import com.office.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpSession;

/**
 * 公告管理控制器
 * 处理系统公告的增删改查操作
 */
@RestController
@RequestMapping("/api/announcement")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    /** 分页查询公告列表 */
    @GetMapping("/list")
    public Result list(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(announcementService.findPage(title, status, pageNum, pageSize));
    }

    /** 获取公告详情 */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(announcementService.findById(id));
    }

    /** 新增公告 */
    @PostMapping
    public Result add(@RequestBody Announcement announcement, HttpSession session) {
        SysUser user = (SysUser) session.getAttribute("loginUser");
        if (user == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        // 强制以当前登录用户为发布人，忽略前端传入的 createUserId
        announcement.setCreateUserId(user.getId());
        announcementService.add(announcement);
        return Result.success("新增成功");
    }

    /** 修改公告 */
    @PutMapping
    public Result update(@RequestBody Announcement announcement) {
        announcementService.update(announcement);
        return Result.success("修改成功");
    }

    /** 删除公告 */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        announcementService.delete(id);
        return Result.success("删除成功");
    }

    /** 获取最新公告(首页展示) */
    @GetMapping("/latest")
    public Result latest() {
        return Result.success(announcementService.findLatest());
    }
}
