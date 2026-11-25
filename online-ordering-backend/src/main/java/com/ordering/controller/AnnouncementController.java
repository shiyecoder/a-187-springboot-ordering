package com.ordering.controller;

import com.ordering.common.PageResult;
import com.ordering.common.Result;
import com.ordering.entity.Announcement;
import com.ordering.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 公告管理控制器
 * 提供系统公告的增删改查及发布管理功能
 * 管理员可以创建、编辑和发布公告，所有用户可以查看已发布的公告
 */
@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    /**
     * 分页查询公告列表
     * 支持按标题、类型和状态进行条件筛选（管理端使用）
     *
     * @param pageNum  当前页码，默认为第1页
     * @param pageSize 每页条数，默认每页10条
     * @param title    公告标题（模糊查询，可选）
     * @param type     公告类型：1-系统公告，2-活动通知，3-其他（可选）
     * @param status   公告状态：0-草稿/下架，1-已发布（可选）
     * @return 分页查询结果
     */
    @GetMapping
    public Result<PageResult<Announcement>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status) {
        PageResult<Announcement> pageResult = announcementService.findList(pageNum, pageSize, title, type, status);
        return Result.success(pageResult);
    }

    /**
     * 获取所有已发布的公告
     * 供前台用户浏览，按创建时间降序排列
     *
     * @return 已发布的公告列表
     */
    @GetMapping("/published")
    public Result<List<Announcement>> published() {
        List<Announcement> announcements = announcementService.findPublished();
        return Result.success(announcements);
    }

    /**
     * 根据ID查询公告详情
     *
     * @param id 公告ID
     * @return 公告详细信息
     */
    @GetMapping("/{id}")
    public Result<Announcement> getById(@PathVariable Long id) {
        Announcement announcement = announcementService.findById(id);
        return Result.success(announcement);
    }

    /**
     * 创建新公告
     *
     * @param announcement 公告信息，包含title、content、type、status等字段
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody Announcement announcement) {
        announcementService.save(announcement);
        return Result.success();
    }

    /**
     * 更新公告信息
     *
     * @param id           公告ID
     * @param announcement 要更新的公告信息
     * @return 操作结果
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody Announcement announcement) {
        announcement.setId(id);
        announcementService.update(announcement);
        return Result.success();
    }

    /**
     * 删除公告
     *
     * @param id 公告ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        announcementService.deleteById(id);
        return Result.success();
    }
}
