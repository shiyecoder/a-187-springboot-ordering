package com.ordering.mapper;

import com.ordering.entity.Cart;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 购物车Mapper接口
 * 负责购物车表（cart）的数据库操作
 * 包含购物车的增删改查功能，支持按用户、菜品、商家维度操作
 */
@Mapper
public interface CartMapper {

    /**
     * 根据用户ID查询购物车列表
     * 关联查询dish和merchant获取菜品名称、图片、价格、商家名称
     *
     * @param userId 用户ID
     * @return 该用户的购物车列表
     */
    List<Cart> findByUserId(Long userId);

    /**
     * 根据用户ID和菜品ID查询购物车记录
     * 用于判断该菜品是否已在购物车中（存在则更新数量）
     *
     * @param userId 用户ID
     * @param dishId 菜品ID
     * @return 购物车记录，不存在则返回null
     */
    Cart findByUserIdAndDishId(@Param("userId") Long userId, @Param("dishId") Long dishId);

    /**
     * 新增购物车记录
     *
     * @param cart 购物车信息
     * @return 影响行数
     */
    int insert(Cart cart);

    /**
     * 更新购物车记录（通常用于修改数量）
     *
     * @param cart 购物车信息
     * @return 影响行数
     */
    int update(Cart cart);

    /**
     * 根据ID删除单条购物车记录
     *
     * @param id 购物车记录ID
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 清空用户的购物车
     *
     * @param userId 用户ID
     * @return 影响行数
     */
    int deleteByUserId(Long userId);

    /**
     * 删除用户在某个商家下的所有购物车记录
     * 下单成功后清除对应商家的购物车
     *
     * @param userId     用户ID
     * @param merchantId 商家ID
     * @return 影响行数
     */
    int deleteByUserIdAndMerchantId(@Param("userId") Long userId, @Param("merchantId") Long merchantId);
}
