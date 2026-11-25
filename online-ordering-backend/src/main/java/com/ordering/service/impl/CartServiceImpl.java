package com.ordering.service.impl;

import com.ordering.entity.Cart;
import com.ordering.mapper.CartMapper;
import com.ordering.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 购物车服务实现类
 * 实现购物车的添加、修改、删除和清空功能
 * 添加购物车时自动检测是否已存在相同菜品，存在则累加数量
 */
@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartMapper cartMapper;

    @Override
    public List<Cart> findByUserId(Long userId) {
        return cartMapper.findByUserId(userId);
    }

    /**
     * 添加菜品到购物车
     * 先检查该用户购物车中是否已有该菜品：
     * - 已存在：在原有数量上累加
     * - 不存在：新增一条购物车记录
     */
    @Override
    public void addToCart(Cart cart) {
        Cart existCart = cartMapper.findByUserIdAndDishId(cart.getUserId(), cart.getDishId());
        if (existCart != null) {
            existCart.setQuantity(existCart.getQuantity() + cart.getQuantity());
            existCart.setUpdateTime(new Date());
            cartMapper.update(existCart);
        } else {
            cart.setCreateTime(new Date());
            cart.setUpdateTime(new Date());
            cartMapper.insert(cart);
        }
    }

    @Override
    public void updateQuantity(Long id, Integer quantity) {
        Cart cart = new Cart();
        cart.setId(id);
        cart.setQuantity(quantity);
        cart.setUpdateTime(new Date());
        cartMapper.update(cart);
    }

    @Override
    public void deleteById(Long id) {
        cartMapper.deleteById(id);
    }

    @Override
    public void clearByUserId(Long userId) {
        cartMapper.deleteByUserId(userId);
    }

    @Override
    public void clearByUserIdAndMerchantId(Long userId, Long merchantId) {
        cartMapper.deleteByUserIdAndMerchantId(userId, merchantId);
    }
}
