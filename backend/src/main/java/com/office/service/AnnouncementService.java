package com.office.service;

import com.office.entity.Announcement;
import com.office.util.PageResult;
import java.util.List;

/**
 * 公告管理服务接口
 * 提供公告的增删改查、分页查询、最新公告查询等业务操作
 *
 * @author office
 */
public interface AnnouncementService {

    /**
     * 分页查询公告列表
     *
     * @param title    公告标题（模糊查询条件，可为空）
     * @param status   公告状态（0-草稿，1-已发布，可为空）
     * @param pageNum  当前页码
     * @param pageSize 每页显示条数
     * @return 分页结果对象
     */
    PageResult findPage(String title, Integer status, int pageNum, int pageSize);

    /**
     * 根据ID查询公告详情
     *
     * @param id 公告ID
     * @return 公告实体对象
     */
    Announcement findById(Long id);

    /**
     * 新增公告
     *
     * @param announcement 公告实体对象
     */
    void add(Announcement announcement);

    /**
     * 修改公告信息
     *
     * @param announcement 公告实体对象
     */
    void update(Announcement announcement);

    /**
     * 根据ID删除公告
     *
     * @param id 公告ID
     */
    void delete(Long id);

    /**
     * 查询最新公告列表
     * 获取最近发布的公告，用于首页展示
     *
     * @return 最新公告列表
     */
    List<Announcement> findLatest();
}
