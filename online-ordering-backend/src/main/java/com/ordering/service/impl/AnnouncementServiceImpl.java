package com.ordering.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ordering.common.PageResult;
import com.ordering.entity.Announcement;
import com.ordering.mapper.AnnouncementMapper;
import com.ordering.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 公告服务实现类
 * 实现公告的增删改查及发布管理功能
 * 已发布状态的公告可在前台展示，按创建时间降序排列
 */
@Service
public class AnnouncementServiceImpl implements AnnouncementService {

    @Autowired
    private AnnouncementMapper announcementMapper;

    @Override
    public Announcement findById(Long id) {
        return announcementMapper.findById(id);
    }

    /**
     * 分页条件查询公告列表
     * 使用PageHelper插件实现物理分页
     */
    @Override
    public PageResult<Announcement> findList(Integer pageNum, Integer pageSize, String title, Integer type, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Announcement> list = announcementMapper.findList(title, type, status);
        PageInfo<Announcement> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public List<Announcement> findPublished() {
        return announcementMapper.findPublished();
    }

    @Override
    public void save(Announcement announcement) {
        announcement.setCreateTime(new Date());
        announcement.setUpdateTime(new Date());
        announcementMapper.insert(announcement);
    }

    @Override
    public void update(Announcement announcement) {
        announcement.setUpdateTime(new Date());
        announcementMapper.update(announcement);
    }

    @Override
    public void deleteById(Long id) {
        announcementMapper.deleteById(id);
    }
}
