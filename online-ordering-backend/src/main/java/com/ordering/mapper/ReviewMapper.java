package com.ordering.mapper;

import com.ordering.entity.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 评价Mapper接口
 * 负责评价表（review）的数据库操作
 * 包含评价的增删改查，支持按用户、商家、评分等维度筛选
 */
@Mapper
public interface ReviewMapper {

    /**
     * 根据评价ID查询评价信息
     * 关联查询sys_user和merchant获取用户名、商家名称、用户头像
     *
     * @param id 评价ID
     * @return 评价信息（包含关联字段），不存在则返回null
     */
    Review findById(Long id);

    /**
     * 条件查询评价列表
     * 支持按用户ID、商家ID、评分进行筛选
     *
     * @param userId     评价用户ID（精确匹配，可为null）
     * @param merchantId 被评价商家ID（精确匹配，可为null）
     * @param rating     评分（精确匹配，可为null）
     * @return 符合条件的评价列表
     */
    List<Review> findList(@Param("userId") Long userId,
                          @Param("merchantId") Long merchantId,
                          @Param("rating") Integer rating);

    /**
     * 根据订单ID查询评价
     * 用于判断订单是否已评价
     *
     * @param orderId 订单ID
     * @return 评价信息，不存在则返回null
     */
    Review findByOrderId(Long orderId);

    /**
     * 新增评价
     *
     * @param review 评价信息
     * @return 影响行数
     */
    int insert(Review review);

    /**
     * 更新评价信息（包含商家回复等）
     * 仅更新非null字段
     *
     * @param review 评价信息
     * @return 影响行数
     */
    int update(Review review);

    /**
     * 根据ID删除评价
     *
     * @param id 评价ID
     * @return 影响行数
     */
    int deleteById(Long id);
}
