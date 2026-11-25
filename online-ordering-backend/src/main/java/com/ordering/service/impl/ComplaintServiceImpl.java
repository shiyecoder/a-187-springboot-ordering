package com.ordering.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ordering.common.PageResult;
import com.ordering.entity.Complaint;
import com.ordering.mapper.ComplaintMapper;
import com.ordering.service.ComplaintService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 投诉服务实现类
 * 实现投诉的提交、查询、处理和删除功能
 * 投诉提交时初始状态为待处理，管理员处理后状态变更为已处理
 */
@Service
public class ComplaintServiceImpl implements ComplaintService {

    @Autowired
    private ComplaintMapper complaintMapper;

    @Override
    public Complaint findById(Long id) {
        return complaintMapper.findById(id);
    }

    /**
     * 分页条件查询投诉列表
     * 使用PageHelper插件实现物理分页
     */
    @Override
    public PageResult<Complaint> findList(Integer pageNum, Integer pageSize, Long userId, Long merchantId, Integer type, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Complaint> list = complaintMapper.findList(userId, merchantId, type, status);
        PageInfo<Complaint> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public void save(Complaint complaint) {
        complaint.setStatus(0);
        complaint.setCreateTime(new Date());
        complaint.setUpdateTime(new Date());
        complaintMapper.insert(complaint);
    }

    /**
     * 处理投诉
     * 设置回复内容、回复时间，将状态变更为已处理(2)
     */
    @Override
    public void handle(Long id, String reply) {
        Complaint complaint = new Complaint();
        complaint.setId(id);
        complaint.setReply(reply);
        complaint.setReplyTime(new Date());
        complaint.setStatus(2);
        complaint.setUpdateTime(new Date());
        complaintMapper.update(complaint);
    }

    @Override
    public void deleteById(Long id) {
        complaintMapper.deleteById(id);
    }
}
