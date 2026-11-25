package com.ordering.service.impl;

import com.ordering.entity.Favorite;
import com.ordering.mapper.FavoriteMapper;
import com.ordering.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 收藏服务实现类
 * 实现商家收藏的查询、切换和删除功能
 * 收藏切换采用toggle模式：已收藏则取消，未收藏则添加
 */
@Service
public class FavoriteServiceImpl implements FavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Override
    public List<Favorite> findByUserId(Long userId) {
        return favoriteMapper.findByUserId(userId);
    }

    @Override
    public boolean isFavorite(Long userId, Long merchantId) {
        Favorite favorite = favoriteMapper.findByUserIdAndMerchantId(userId, merchantId);
        return favorite != null;
    }

    /**
     * 切换收藏状态
     * 查询是否已存在收藏记录：
     * - 已存在：删除收藏（取消收藏）
     * - 不存在：新增收藏记录
     */
    @Override
    public void toggle(Long userId, Long merchantId) {
        Favorite existing = favoriteMapper.findByUserIdAndMerchantId(userId, merchantId);
        if (existing != null) {
            favoriteMapper.deleteById(existing.getId());
        } else {
            Favorite favorite = new Favorite();
            favorite.setUserId(userId);
            favorite.setMerchantId(merchantId);
            favorite.setCreateTime(new Date());
            favoriteMapper.insert(favorite);
        }
    }

    @Override
    public void deleteById(Long id) {
        favoriteMapper.deleteById(id);
    }
}
