package com.ordering.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ordering.common.PageResult;
import com.ordering.entity.DishCategory;
import com.ordering.mapper.DishCategoryMapper;
import com.ordering.service.DishCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 菜品分类服务实现类
 * 实现菜品分类的增删改查功能
 * 分类与商家关联，每个商家可以维护自己的菜品分类体系
 */
@Service
public class DishCategoryServiceImpl implements DishCategoryService {

    @Autowired
    private DishCategoryMapper dishCategoryMapper;

    @Override
    public DishCategory findById(Long id) {
        return dishCategoryMapper.findById(id);
    }

    /**
     * 分页条件查询菜品分类列表
     * 使用PageHelper插件实现物理分页
     */
    @Override
    public PageResult<DishCategory> findList(Integer pageNum, Integer pageSize, Long merchantId, Integer status, String categoryName) {
        PageHelper.startPage(pageNum, pageSize);
        List<DishCategory> list = dishCategoryMapper.findList(merchantId, status, categoryName);
        PageInfo<DishCategory> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public List<DishCategory> findByMerchantId(Long merchantId) {
        return dishCategoryMapper.findByMerchantId(merchantId);
    }

    @Override
    public void save(DishCategory category) {
        category.setCreateTime(new Date());
        category.setUpdateTime(new Date());
        dishCategoryMapper.insert(category);
    }

    @Override
    public void update(DishCategory category) {
        category.setUpdateTime(new Date());
        dishCategoryMapper.update(category);
    }

    @Override
    public void deleteById(Long id) {
        dishCategoryMapper.deleteById(id);
    }
}
