package com.ordering.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ordering.common.PageResult;
import com.ordering.entity.Dish;
import com.ordering.mapper.DishMapper;
import com.ordering.service.DishService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 菜品服务实现类
 * 实现菜品信息的增删改查及销量统计功能
 * 菜品属于某个商家的某个分类，支持上架/下架状态管理
 */
@Service
public class DishServiceImpl implements DishService {

    @Autowired
    private DishMapper dishMapper;

    @Override
    public Dish findById(Long id) {
        return dishMapper.findById(id);
    }

    /**
     * 分页条件查询菜品列表
     * 使用PageHelper插件实现物理分页
     */
    @Override
    public PageResult<Dish> findList(Integer pageNum, Integer pageSize, Long merchantId, Long categoryId, String dishName, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Dish> list = dishMapper.findList(merchantId, categoryId, dishName, status);
        PageInfo<Dish> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public List<Dish> findByMerchantId(Long merchantId) {
        return dishMapper.findByMerchantId(merchantId);
    }

    @Override
    public void save(Dish dish) {
        dish.setCreateTime(new Date());
        dish.setUpdateTime(new Date());
        dishMapper.insert(dish);
    }

    @Override
    public void update(Dish dish) {
        dish.setUpdateTime(new Date());
        dishMapper.update(dish);
    }

    @Override
    public void deleteById(Long id) {
        dishMapper.deleteById(id);
    }

    @Override
    public int countTotal() {
        return dishMapper.countTotal();
    }

    @Override
    public List<Map<String, Object>> findTopSales(int limit) {
        return dishMapper.findTopSales(limit);
    }

    @Override
    public List<Map<String, Object>> findTopSalesByMerchantId(Long merchantId, int limit) {
        return dishMapper.findTopSalesByMerchantId(merchantId, limit);
    }
}
