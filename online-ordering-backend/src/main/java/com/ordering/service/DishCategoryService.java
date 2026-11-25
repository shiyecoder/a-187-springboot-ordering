package com.ordering.service;

import com.ordering.common.PageResult;
import com.ordering.entity.DishCategory;

import java.util.List;

/**
 * 菜品分类服务接口
 * 提供菜品分类管理的业务逻辑操作，包括分类信息的增删改查功能
 */
public interface DishCategoryService {

    /**
     * 根据ID查询菜品分类信息
     *
     * @param id 分类ID
     * @return 分类信息，不存在则返回null
     */
    DishCategory findById(Long id);

    /**
     * 分页条件查询菜品分类列表
     *
     * @param pageNum      当前页码
     * @param pageSize     每页条数
     * @param merchantId   商家ID（可为null）
     * @param status       分类状态（可为null）
     * @param categoryName 分类名称（模糊查询，可为null）
     * @return 分页查询结果
     */
    PageResult<DishCategory> findList(Integer pageNum, Integer pageSize, Long merchantId, Integer status, String categoryName);

    /**
     * 根据商家ID查询其所有菜品分类
     *
     * @param merchantId 商家ID
     * @return 该商家的分类列表
     */
    List<DishCategory> findByMerchantId(Long merchantId);

    /**
     * 新增菜品分类
     *
     * @param category 分类信息
     */
    void save(DishCategory category);

    /**
     * 更新菜品分类信息
     *
     * @param category 分类信息（需包含分类ID）
     */
    void update(DishCategory category);

    /**
     * 根据ID删除菜品分类
     *
     * @param id 分类ID
     */
    void deleteById(Long id);
}
