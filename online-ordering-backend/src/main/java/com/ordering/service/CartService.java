package com.ordering.service;

import com.ordering.entity.Cart;

import java.util.List;

/**
 * 购物车服务接口
 * 提供购物车管理的业务逻辑操作，包括购物车项的添加、修改、删除和清空功能
 */
public interface CartService {

    /**
     * 根据用户ID查询购物车列表
     * 返回用户购物车中所有的菜品信息
     *
     * @param userId 用户ID
     * @return 购物车列表（包含菜品名称、图片、价格等关联信息）
     */
    List<Cart> findByUserId(Long userId);

    /**
     * 添加菜品到购物车
     * 如果该菜品已存在于购物车中，则增加数量；否则新增一条购物车记录
     *
     * @param cart 购物车信息（需包含userId、merchantId、dishId、quantity）
     */
    void addToCart(Cart cart);

    /**
     * 修改购物车中菜品的数量
     *
     * @param id       购物车记录ID
     * @param quantity 新的数量
     */
    void updateQuantity(Long id, Integer quantity);

    /**
     * 根据ID删除购物车中的单条记录
     *
     * @param id 购物车记录ID
     */
    void deleteById(Long id);

    /**
     * 清空用户的所有购物车记录
     *
     * @param userId 用户ID
     */
    void clearByUserId(Long userId);

    /**
     * 清空用户在指定商家的购物车记录
     * 通常在下单成功后调用
     *
     * @param userId     用户ID
     * @param merchantId 商家ID
     */
    void clearByUserIdAndMerchantId(Long userId, Long merchantId);
}
