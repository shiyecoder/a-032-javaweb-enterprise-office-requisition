package com.office.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.office.entity.Announcement;
import com.office.mapper.AnnouncementMapper;
import com.office.service.AnnouncementService;
import com.office.util.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * 公告管理服务实现类
 * 实现公告的增删改查、分页查询、最新公告获取等业务逻辑
 *
 * @author office
 */
@Service
public class AnnouncementServiceImpl implements AnnouncementService {

    /** 注入公告数据访问层Mapper */
    @Autowired
    private AnnouncementMapper announcementMapper;

    /**
     * 分页查询公告列表
     * 使用PageHelper实现物理分页，支持按公告标题和状态进行筛选
     *
     * @param title    公告标题（模糊查询）
     * @param status   公告状态
     * @param pageNum  当前页码
     * @param pageSize 每页条数
     * @return 分页结果对象
     */
    @Override
    public PageResult findPage(String title, Integer status, int pageNum, int pageSize) {
        // 使用PageHelper设置分页参数
        PageHelper.startPage(pageNum, pageSize);
        // 执行条件查询
        List<Announcement> list = announcementMapper.selectList(title, status);
        // 包装分页信息
        PageInfo<Announcement> pageInfo = new PageInfo<>(list);
        return new PageResult(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 根据ID查询公告详情
     *
     * @param id 公告ID
     * @return 公告实体对象
     */
    @Override
    public Announcement findById(Long id) {
        return announcementMapper.selectById(id);
    }

    /**
     * 新增公告
     *
     * @param announcement 公告实体对象
     */
    @Override
    public void add(Announcement announcement) {
        announcementMapper.insert(announcement);
    }

    /**
     * 修改公告信息
     *
     * @param announcement 公告实体对象
     */
    @Override
    public void update(Announcement announcement) {
        announcementMapper.update(announcement);
    }

    /**
     * 根据ID删除公告
     *
     * @param id 公告ID
     */
    @Override
    public void delete(Long id) {
        announcementMapper.deleteById(id);
    }

    /**
     * 查询最新公告列表
     * 获取最近发布的公告数据，通常按发布时间倒序排列取前N条
     * 用于系统首页/仪表盘展示最新公告
     *
     * @return 最新公告列表
     */
    @Override
    public List<Announcement> findLatest() {
        return announcementMapper.selectLatest();
    }
}
