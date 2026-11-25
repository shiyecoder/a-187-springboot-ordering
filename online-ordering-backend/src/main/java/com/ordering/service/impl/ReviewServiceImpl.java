package com.ordering.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ordering.common.PageResult;
import com.ordering.entity.Review;
import com.ordering.mapper.ReviewMapper;
import com.ordering.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 评价服务实现类
 * 实现评价的发布、查询、商家回复和删除功能
 * 商家回复时自动记录回复时间
 */
@Service
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewMapper reviewMapper;

    @Override
    public Review findById(Long id) {
        return reviewMapper.findById(id);
    }

    /**
     * 分页条件查询评价列表
     * 使用PageHelper插件实现物理分页
     */
    @Override
    public PageResult<Review> findList(Integer pageNum, Integer pageSize, Long userId, Long merchantId, Integer rating) {
        PageHelper.startPage(pageNum, pageSize);
        List<Review> list = reviewMapper.findList(userId, merchantId, rating);
        PageInfo<Review> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public void save(Review review) {
        review.setStatus(1);
        review.setCreateTime(new Date());
        review.setUpdateTime(new Date());
        reviewMapper.insert(review);
    }

    /**
     * 商家回复评价
     * 设置回复内容并自动记录回复时间
     */
    @Override
    public void reply(Long id, String reply) {
        Review review = new Review();
        review.setId(id);
        review.setReply(reply);
        review.setReplyTime(new Date());
        review.setUpdateTime(new Date());
        reviewMapper.update(review);
    }

    @Override
    public void deleteById(Long id) {
        reviewMapper.deleteById(id);
    }
}
