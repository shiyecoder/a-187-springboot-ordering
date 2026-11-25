package com.ordering.mapper;

import com.ordering.entity.Merchant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 商家Mapper接口
 * 负责商家表（merchant）的数据库操作
 * 包含商家信息的增删改查、统计以及销量排行等功能
 */
@Mapper
public interface MerchantMapper {

    /**
     * 根据商家ID查询商家信息
     * 关联查询sys_user表获取用户名
     *
     * @param id 商家ID
     * @return 商家信息（包含关联用户名），不存在则返回null
     */
    Merchant findById(Long id);

    /**
     * 根据关联用户ID查询商家信息
     *
     * @param userId 关联的系统用户ID
     * @return 商家信息，不存在则返回null
     */
    Merchant findByUserId(Long userId);

    /**
     * 条件查询商家列表
     * 支持按店铺名称、状态、关联用户ID进行筛选
     *
     * @param storeName 店铺名称（模糊匹配，可为null）
     * @param status    店铺状态（精确匹配，可为null）
     * @param userId    关联用户ID（精确匹配，可为null）
     * @return 符合条件的商家列表
     */
    List<Merchant> findList(@Param("storeName") String storeName,
                            @Param("status") Integer status,
                            @Param("userId") Long userId);

    /**
     * 新增商家
     *
     * @param merchant 商家信息
     * @return 影响行数
     */
    int insert(Merchant merchant);

    /**
     * 更新商家信息
     * 仅更新非null字段
     *
     * @param merchant 商家信息
     * @return 影响行数
     */
    int update(Merchant merchant);

    /**
     * 根据ID删除商家
     *
     * @param id 商家ID
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 统计商家总数
     *
     * @return 商家总数
     */
    int countTotal();

    /**
     * 查询销量排行前N名的商家
     * 按月销量降序排列
     *
     * @param limit 返回数量
     * @return 商家名称和月销量的列表，每项包含store_name和monthly_sales字段
     */
    List<Map<String, Object>> findTopSales(@Param("limit") int limit);
}
