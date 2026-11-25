package com.office.mapper;

import com.office.entity.Announcement;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 公告通知数据访问接口
 * 提供公告通知信息的增删改查等数据库操作方法
 */
public interface AnnouncementMapper {

    /**
     * 条件查询公告列表
     * @param title 公告标题（模糊查询，可为空）
     * @param status 公告状态（可为空：0-草稿，1-已发布）
     * @return 符合条件的公告列表
     */
    List<Announcement> selectList(@Param("title") String title, @Param("status") Integer status);

    /**
     * 根据主键ID查询公告详情
     * @param id 公告ID
     * @return 公告实体对象，不存在则返回null
     */
    Announcement selectById(Long id);

    /**
     * 新增公告
     * @param announcement 公告实体对象
     * @return 影响的行数
     */
    int insert(Announcement announcement);

    /**
     * 更新公告信息
     * @param announcement 公告实体对象（包含需要更新的字段）
     * @return 影响的行数
     */
    int update(Announcement announcement);

    /**
     * 根据主键ID删除公告
     * @param id 公告ID
     * @return 影响的行数
     */
    int deleteById(Long id);

    /**
     * 查询最新公告列表
     * 按发布时间倒序排列，用于首页展示最新公告
     * @return 最新公告列表（已发布状态）
     */
    List<Announcement> selectLatest();
}
