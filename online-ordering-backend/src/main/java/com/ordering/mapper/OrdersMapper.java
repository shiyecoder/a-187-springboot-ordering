package com.ordering.mapper;

import com.ordering.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 订单Mapper接口
 * 负责订单表（orders）的数据库操作
 * 包含订单的增删改查、多维度统计（全局/按商家/按时间/按状态）等功能
 */
@Mapper
public interface OrdersMapper {

    /**
     * 根据订单ID查询订单信息
     * 关联查询sys_user和merchant获取用户名和商家名称
     *
     * @param id 订单ID
     * @return 订单信息（包含用户名和商家名称），不存在则返回null
     */
    Orders findById(Long id);

    /**
     * 根据订单编号查询订单信息
     *
     * @param orderNo 订单编号
     * @return 订单信息，不存在则返回null
     */
    Orders findByOrderNo(String orderNo);

    /**
     * 条件查询订单列表
     * 支持按订单编号、用户ID、商家ID、状态进行筛选
     *
     * @param orderNo    订单编号（模糊匹配，可为null）
     * @param userId     用户ID（精确匹配，可为null）
     * @param merchantId 商家ID（精确匹配，可为null）
     * @param status     订单状态（精确匹配，可为null）
     * @return 符合条件的订单列表
     */
    List<Orders> findList(@Param("orderNo") String orderNo,
                          @Param("userId") Long userId,
                          @Param("merchantId") Long merchantId,
                          @Param("status") Integer status);

    /**
     * 新增订单
     *
     * @param orders 订单信息
     * @return 影响行数
     */
    int insert(Orders orders);

    /**
     * 更新订单信息
     * 仅更新非null字段
     *
     * @param orders 订单信息
     * @return 影响行数
     */
    int update(Orders orders);

    /**
     * 统计订单总数（全局）
     *
     * @return 订单总数
     */
    int countTotal();

    /**
     * 按状态统计订单数量
     *
     * @param status 订单状态
     * @return 对应状态的订单数量
     */
    int countByStatus(Integer status);

    /**
     * 统计今日订单数（全局）
     *
     * @return 今日订单数
     */
    int countToday();

    /**
     * 统计订单总金额（全局，sum of pay_amount）
     *
     * @return 订单总金额，无数据时返回0
     */
    Double sumTotalAmount();

    /**
     * 统计近N天每天的订单数
     * 用于数据统计图表展示
     *
     * @param days 天数
     * @return 日期和对应订单数的列表，每项包含date和count字段
     */
    List<Map<String, Object>> countRecentDays(@Param("days") int days);

    /**
     * 按状态分组统计订单数量
     * 用于订单状态分布图表展示
     *
     * @return 状态和对应订单数的列表，每项包含status和count字段
     */
    List<Map<String, Object>> countByStatusGroup();

    /**
     * 统计近N天每天的订单金额
     * 用于营收趋势图表展示
     *
     * @param days 天数
     * @return 日期和对应金额的列表，每项包含date和amount字段
     */
    List<Map<String, Object>> sumRecentDays(@Param("days") int days);

    /* ==================== 按商家维度的统计方法 ==================== */

    /**
     * 获取指定商家的综合统计数据
     * 包含今日/本月订单数和营业额、待处理订单数
     *
     * @param merchantId 商家ID
     * @return 统计数据Map，包含todayOrderCount、todayAmount、monthOrderCount、monthAmount、pendingOrders
     */
    Map<String, Object> getMerchantStats(@Param("merchantId") Long merchantId);

    /**
     * 统计指定商家的订单总数
     *
     * @param merchantId 商家ID
     * @return 该商家的订单总数
     */
    int countByMerchantId(Long merchantId);

    /**
     * 统计指定商家的订单总金额
     *
     * @param merchantId 商家ID
     * @return 该商家的订单总金额
     */
    Double sumByMerchantId(Long merchantId);

    /**
     * 统计指定商家今日的订单数
     *
     * @param merchantId 商家ID
     * @return 该商家今日的订单数
     */
    int countTodayByMerchantId(Long merchantId);

    /**
     * 统计指定商家今日的订单金额
     *
     * @param merchantId 商家ID
     * @return 该商家今日的订单金额
     */
    Double sumTodayByMerchantId(Long merchantId);

    /**
     * 统计指定商家近N天每天的订单数
     *
     * @param merchantId 商家ID
     * @param days       天数
     * @return 日期和对应订单数的列表
     */
    List<Map<String, Object>> countRecentDaysByMerchantId(@Param("merchantId") Long merchantId,
                                                          @Param("days") int days);

    /**
     * 统计指定商家近N天每天的营业额
     *
     * @param merchantId 商家ID
     * @param days       天数
     * @return 日期和对应营业额的列表
     */
    List<Map<String, Object>> sumRecentDaysByMerchantId(@Param("merchantId") Long merchantId,
                                                        @Param("days") int days);
}
