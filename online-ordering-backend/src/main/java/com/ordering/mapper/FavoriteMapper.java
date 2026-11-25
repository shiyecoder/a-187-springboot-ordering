package com.ordering.mapper;

import com.ordering.entity.Favorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 收藏Mapper接口
 * 负责收藏表（favorite）的数据库操作
 * 包含用户收藏商家的增删查功能
 */
@Mapper
public interface FavoriteMapper {

    /**
     * 根据用户ID查询其收藏的商家列表
     * 关联查询merchant获取商家名称、Logo、评分等信息
     *
     * @param userId 用户ID
     * @return 该用户的收藏列表
     */
    List<Favorite> findByUserId(Long userId);

    /**
     * 根据用户ID和商家ID查询收藏记录
     * 用于判断用户是否已收藏某商家
     *
     * @param userId     用户ID
     * @param merchantId 商家ID
     * @return 收藏记录，不存在则返回null
     */
    Favorite findByUserIdAndMerchantId(@Param("userId") Long userId, @Param("merchantId") Long merchantId);

    /**
     * 新增收藏记录
     *
     * @param favorite 收藏信息
     * @return 影响行数
     */
    int insert(Favorite favorite);

    /**
     * 根据ID删除收藏记录
     *
     * @param id 收藏记录ID
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 根据用户ID和商家ID删除收藏记录
     * 用于取消收藏操作
     *
     * @param userId     用户ID
     * @param merchantId 商家ID
     * @return 影响行数
     */
    int deleteByUserIdAndMerchantId(@Param("userId") Long userId, @Param("merchantId") Long merchantId);
}
