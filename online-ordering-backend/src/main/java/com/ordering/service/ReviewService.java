package com.ordering.service;

import com.ordering.common.PageResult;
import com.ordering.entity.Review;

/**
 * 评价服务接口
 * 提供订单评价管理的业务逻辑操作，包括评价的发布、查询、商家回复和删除功能
 */
public interface ReviewService {

    /**
     * 根据ID查询评价详情
     *
     * @param id 评价ID
     * @return 评价信息，不存在则返回null
     */
    Review findById(Long id);

    /**
     * 分页条件查询评价列表
     *
     * @param pageNum    当前页码
     * @param pageSize   每页条数
     * @param userId     评价用户ID（可为null）
     * @param merchantId 被评价商家ID（可为null）
     * @param rating     评分（可为null）
     * @return 分页查询结果
     */
    PageResult<Review> findList(Integer pageNum, Integer pageSize, Long userId, Long merchantId, Integer rating);

    /**
     * 发布评价
     * 用户对已完成的订单进行评价
     *
     * @param review 评价信息（需包含orderId、userId、merchantId、rating、content）
     */
    void save(Review review);

    /**
     * 商家回复评价
     * 商家对用户的评价进行回复
     *
     * @param id    评价ID
     * @param reply 回复内容
     */
    void reply(Long id, String reply);

    /**
     * 根据ID删除评价
     *
     * @param id 评价ID
     */
    void deleteById(Long id);
}
