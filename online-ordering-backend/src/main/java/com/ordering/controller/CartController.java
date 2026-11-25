package com.ordering.controller;

import com.ordering.common.Result;
import com.ordering.entity.Cart;
import com.ordering.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 购物车控制器
 * 提供购物车的增删改查及清空操作
 * 用户在浏览菜品时可将菜品加入购物车，在购物车中调整数量后进行下单
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    /**
     * 获取当前用户的购物车列表
     * 返回购物车中所有菜品及其关联的菜品名称、图片、价格和商家名称
     *
     * @param request HTTP请求对象，从中获取当前登录用户的ID
     * @return 购物车列表
     */
    @GetMapping
    public Result<List<Cart>> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Cart> cartList = cartService.findByUserId(userId);
        return Result.success(cartList);
    }

    /**
     * 添加菜品到购物车
     * 如果该菜品已在购物车中，则自动累加数量；否则创建新的购物车记录
     *
     * @param cart    购物车信息，需包含merchantId（商家ID）、dishId（菜品ID）和quantity（数量）
     * @param request HTTP请求对象
     * @return 操作结果
     */
    @PostMapping
    public Result<?> add(@RequestBody Cart cart, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        cart.setUserId(userId);
        cartService.addToCart(cart);
        return Result.success();
    }

    /**
     * 修改购物车中菜品的数量
     *
     * @param id   购物车记录ID
     * @param cart 包含新数量的购物车对象
     * @return 操作结果
     */
    @PutMapping("/{id}")
    public Result<?> updateQuantity(@PathVariable Long id, @RequestBody Cart cart) {
        cartService.updateQuantity(id, cart.getQuantity());
        return Result.success();
    }

    /**
     * 删除购物车中的单条记录
     *
     * @param id 购物车记录ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        cartService.deleteById(id);
        return Result.success();
    }

    /**
     * 清空当前用户的所有购物车记录
     *
     * @param request HTTP请求对象
     * @return 操作结果
     */
    @DeleteMapping("/clear")
    public Result<?> clear(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        cartService.clearByUserId(userId);
        return Result.success();
    }

    /**
     * 清空当前用户在指定商家的购物车记录
     * 通常用于下单后自动清除已下单商家的购物车数据
     *
     * @param merchantId 商家ID
     * @param request    HTTP请求对象
     * @return 操作结果
     */
    @DeleteMapping("/merchant/{merchantId}")
    public Result<?> clearByMerchant(@PathVariable Long merchantId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        cartService.clearByUserIdAndMerchantId(userId, merchantId);
        return Result.success();
    }
}
