package com.ordering.service;

import com.ordering.entity.Favorite;

import java.util.List;

/**
 * 收藏服务接口
 * 提供用户收藏商家的业务逻辑操作，包括收藏列表查询、收藏/取消收藏等功能
 */
public interface FavoriteService {

    /**
     * 根据用户ID查询其收藏的商家列表
     *
     * @param userId 用户ID
     * @return 收藏列表（包含商家名称、Logo、评分等关联信息）
     */
    List<Favorite> findByUserId(Long userId);

    /**
     * 判断用户是否已收藏指定商家
     *
     * @param userId     用户ID
     * @param merchantId 商家ID
     * @return true-已收藏，false-未收藏
     */
    boolean isFavorite(Long userId, Long merchantId);

    /**
     * 切换收藏状态
     * 如果已收藏则取消收藏，如果未收藏则添加收藏
     *
     * @param userId     用户ID
     * @param merchantId 商家ID
     */
    void toggle(Long userId, Long merchantId);

    /**
     * 根据ID删除收藏记录
     *
     * @param id 收藏记录ID
     */
    void deleteById(Long id);
}
