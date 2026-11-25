package com.ordering.service;

import com.ordering.common.PageResult;
import com.ordering.entity.Announcement;

import java.util.List;

/**
 * 公告服务接口
 * 提供系统公告管理的业务逻辑操作，包括公告的增删改查及发布管理功能
 */
public interface AnnouncementService {

    /**
     * 根据ID查询公告详情
     *
     * @param id 公告ID
     * @return 公告信息，不存在则返回null
     */
    Announcement findById(Long id);

    /**
     * 分页条件查询公告列表
     *
     * @param pageNum  当前页码
     * @param pageSize 每页条数
     * @param title    公告标题（模糊查询，可为null）
     * @param type     公告类型（可为null）
     * @param status   公告状态（可为null）
     * @return 分页查询结果
     */
    PageResult<Announcement> findList(Integer pageNum, Integer pageSize, String title, Integer type, Integer status);

    /**
     * 查询所有已发布的公告
     * 按创建时间降序排列，用于前台展示
     *
     * @return 已发布的公告列表
     */
    List<Announcement> findPublished();

    /**
     * 新增公告
     *
     * @param announcement 公告信息
     */
    void save(Announcement announcement);

    /**
     * 更新公告信息
     *
     * @param announcement 公告信息（需包含公告ID）
     */
    void update(Announcement announcement);

    /**
     * 根据ID删除公告
     *
     * @param id 公告ID
     */
    void deleteById(Long id);
}
