package com.ordering.service;

import com.ordering.common.PageResult;
import com.ordering.entity.Dish;

import java.util.List;
import java.util.Map;

/**
 * 菜品服务接口
 * 提供菜品管理的业务逻辑操作，包括菜品信息的增删改查及销量统计功能
 */
public interface DishService {

    /**
     * 根据ID查询菜品信息
     *
     * @param id 菜品ID
     * @return 菜品信息，不存在则返回null
     */
    Dish findById(Long id);

    /**
     * 分页条件查询菜品列表
     *
     * @param pageNum    当前页码
     * @param pageSize   每页条数
     * @param merchantId 商家ID（可为null）
     * @param categoryId 分类ID（可为null）
     * @param dishName   菜品名称（模糊查询，可为null）
     * @param status     菜品状态（可为null）
     * @return 分页查询结果
     */
    PageResult<Dish> findList(Integer pageNum, Integer pageSize, Long merchantId, Long categoryId, String dishName, Integer status);

    /**
     * 根据商家ID查询其所有菜品
     *
     * @param merchantId 商家ID
     * @return 该商家的菜品列表
     */
    List<Dish> findByMerchantId(Long merchantId);

    /**
     * 新增菜品
     *
     * @param dish 菜品信息
     */
    void save(Dish dish);

    /**
     * 更新菜品信息
     *
     * @param dish 菜品信息（需包含菜品ID）
     */
    void update(Dish dish);

    /**
     * 根据ID删除菜品
     *
     * @param id 菜品ID
     */
    void deleteById(Long id);

    /**
     * 统计菜品总数
     *
     * @return 菜品总数
     */
    int countTotal();

    /**
     * 查询销量排行前N的菜品
     *
     * @param limit 返回数量
     * @return 菜品名称和销量的列表
     */
    List<Map<String, Object>> findTopSales(int limit);

    /**
     * 查询指定商家销量排行前N的菜品
     *
     * @param merchantId 商家ID
     * @param limit      返回数量
     * @return 菜品名称和销量的列表
     */
    List<Map<String, Object>> findTopSalesByMerchantId(Long merchantId, int limit);
}
