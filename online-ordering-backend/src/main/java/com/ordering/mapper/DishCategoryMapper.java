package com.ordering.mapper;

import com.ordering.entity.DishCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜品分类Mapper接口
 * 负责菜品分类表（dish_category）的数据库操作
 * 包含分类信息的增删改查功能
 */
@Mapper
public interface DishCategoryMapper {

    /**
     * 根据分类ID查询分类信息
     *
     * @param id 分类ID
     * @return 分类信息（包含商家名称），不存在则返回null
     */
    DishCategory findById(Long id);

    /**
     * 条件查询分类列表
     * 支持按商家ID、状态、分类名称进行筛选
     *
     * @param merchantId   商家ID（精确匹配，可为null）
     * @param status       分类状态（精确匹配，可为null）
     * @param categoryName 分类名称（模糊匹配，可为null）
     * @return 符合条件的分类列表
     */
    List<DishCategory> findList(@Param("merchantId") Long merchantId,
                                @Param("status") Integer status,
                                @Param("categoryName") String categoryName);

    /**
     * 根据商家ID查询其所有分类
     *
     * @param merchantId 商家ID
     * @return 该商家的分类列表
     */
    List<DishCategory> findByMerchantId(Long merchantId);

    /**
     * 新增菜品分类
     *
     * @param category 分类信息
     * @return 影响行数
     */
    int insert(DishCategory category);

    /**
     * 更新分类信息
     * 仅更新非null字段
     *
     * @param category 分类信息
     * @return 影响行数
     */
    int update(DishCategory category);

    /**
     * 根据ID删除分类
     *
     * @param id 分类ID
     * @return 影响行数
     */
    int deleteById(Long id);
}
