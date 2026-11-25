package com.ordering.controller;

import com.ordering.common.Result;
import com.ordering.entity.Favorite;
import com.ordering.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 收藏管理控制器
 * 提供用户收藏商家的相关操作，包括查看收藏列表、检查收藏状态、切换收藏和删除收藏
 * 用户可以收藏常用商家，方便快速访问
 */
@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    /**
     * 获取当前用户的收藏列表
     * 返回所有已收藏的商家信息，包含商家名称、Logo和评分
     *
     * @param request HTTP请求对象，从中获取当前登录用户的ID
     * @return 收藏的商家列表
     */
    @GetMapping
    public Result<List<Favorite>> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Favorite> favorites = favoriteService.findByUserId(userId);
        return Result.success(favorites);
    }

    /**
     * 检查当前用户是否已收藏指定商家
     * 用于前端页面展示收藏按钮的状态（已收藏/未收藏）
     *
     * @param merchantId 商家ID
     * @param request    HTTP请求对象
     * @return true-已收藏，false-未收藏
     */
    @GetMapping("/check/{merchantId}")
    public Result<Boolean> check(@PathVariable Long merchantId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean isFavorite = favoriteService.isFavorite(userId, merchantId);
        return Result.success(isFavorite);
    }

    /**
     * 切换收藏状态
     * 如果当前未收藏则添加收藏，如果已收藏则取消收藏
     *
     * @param merchantId 商家ID
     * @param request    HTTP请求对象
     * @return 操作结果
     */
    @PostMapping("/toggle/{merchantId}")
    public Result<?> toggle(@PathVariable Long merchantId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        favoriteService.toggle(userId, merchantId);
        return Result.success();
    }

    /**
     * 删除收藏记录
     *
     * @param id 收藏记录ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        favoriteService.deleteById(id);
        return Result.success();
    }
}
