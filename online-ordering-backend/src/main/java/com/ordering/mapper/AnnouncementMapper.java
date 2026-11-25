package com.ordering.mapper;

import com.ordering.entity.Announcement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 公告Mapper接口
 * 负责公告表（announcement）的数据库操作
 * 包含公告的增删改查以及查询已发布公告等功能
 */
@Mapper
public interface AnnouncementMapper {

    /**
     * 根据公告ID查询公告信息
     *
     * @param id 公告ID
     * @return 公告信息，不存在则返回null
     */
    Announcement findById(Long id);

    /**
     * 条件查询公告列表
     * 支持按标题、类型、状态进行筛选
     *
     * @param title  公告标题（模糊匹配，可为null）
     * @param type   公告类型（精确匹配，可为null）
     * @param status 公告状态（精确匹配，可为null）
     * @return 符合条件的公告列表
     */
    List<Announcement> findList(@Param("title") String title,
                                @Param("type") Integer type,
                                @Param("status") Integer status);

    /**
     * 查询所有已发布的公告
     * 按创建时间倒序排列，用于前台展示
     *
     * @return 已发布的公告列表
     */
    List<Announcement> findPublished();

    /**
     * 新增公告
     *
     * @param announcement 公告信息
     * @return 影响行数
     */
    int insert(Announcement announcement);

    /**
     * 更新公告信息
     * 仅更新非null字段
     *
     * @param announcement 公告信息
     * @return 影响行数
     */
    int update(Announcement announcement);

    /**
     * 根据ID删除公告
     *
     * @param id 公告ID
     * @return 影响行数
     */
    int deleteById(Long id);
}
