package com.ordering.mapper;

import com.ordering.entity.Dish;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 菜品Mapper接口
 * 负责菜品表（dish）的数据库操作
 * 包含菜品的增删改查、销量统计与排行等功能
 */
@Mapper
public interface DishMapper {

    /**
     * 根据菜品ID查询菜品信息
     * 关联查询merchant和dish_category获取商家名称和分类名称
     *
     * @param id 菜品ID
     * @return 菜品信息（包含商家名称和分类名称），不存在则返回null
     */
    Dish findById(Long id);

    /**
     * 条件查询菜品列表
     * 支持按商家ID、分类ID、菜品名称、状态进行筛选
     *
     * @param merchantId 商家ID（精确匹配，可为null）
     * @param categoryId 分类ID（精确匹配，可为null）
     * @param dishName   菜品名称（模糊匹配，可为null）
     * @param status     菜品状态（精确匹配，可为null）
     * @return 符合条件的菜品列表
     */
    List<Dish> findList(@Param("merchantId") Long merchantId,
                        @Param("categoryId") Long categoryId,
                        @Param("dishName") String dishName,
                        @Param("status") Integer status);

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
     * @return 影响行数
     */
    int insert(Dish dish);

    /**
     * 更新菜品信息
     * 仅更新非null字段
     *
     * @param dish 菜品信息
     * @return 影响行数
     */
    int update(Dish dish);

    /**
     * 根据ID删除菜品
     *
     * @param id 菜品ID
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 统计菜品总数
     *
     * @return 菜品总数
     */
    int countTotal();

    /**
     * 查询销量排行前N名的菜品
     * 按累计销量降序排列
     *
     * @param limit 返回数量
     * @return 菜品名称和销量的列表，每项包含dish_name和sales字段
     */
    List<Map<String, Object>> findTopSales(@Param("limit") int limit);

    /**
     * 查询指定商家销量排行前N名的菜品
     *
     * @param merchantId 商家ID
     * @param limit      返回数量
     * @return 菜品名称和销量的列表，每项包含dish_name和sales字段
     */
    List<Map<String, Object>> findTopSalesByMerchantId(@Param("merchantId") Long merchantId, @Param("limit") int limit);

    /**
     * 更新菜品销量
     * 下单成功后增加菜品的累计销量
     *
     * @param id    菜品ID
     * @param sales 增加的销量
     * @return 影响行数
     */
    int updateSales(@Param("id") Long id, @Param("sales") Integer sales);
}
