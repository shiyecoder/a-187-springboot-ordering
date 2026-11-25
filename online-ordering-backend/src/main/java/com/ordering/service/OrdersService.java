package com.ordering.service;

import com.ordering.common.PageResult;
import com.ordering.entity.Orders;

import java.util.List;
import java.util.Map;

/**
 * 订单服务接口
 * 提供订单管理的核心业务逻辑操作，包括订单创建、状态流转、查询和统计分析等功能
 * 订单状态流转：待支付(0) -> 待接单(1) -> 已接单(2) -> 配送中(3) -> 已完成(4)
 * 任意未完成状态均可取消(5)
 */
public interface OrdersService {

    /**
     * 根据ID查询订单详情
     * 包含订单明细列表
     *
     * @param id 订单ID
     * @return 订单信息（包含订单明细），不存在则返回null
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
     * 分页条件查询订单列表
     *
     * @param pageNum    当前页码
     * @param pageSize   每页条数
     * @param orderNo    订单编号（模糊查询，可为null）
     * @param userId     用户ID（可为null）
     * @param merchantId 商家ID（可为null）
     * @param status     订单状态（可为null）
     * @return 分页查询结果
     */
    PageResult<Orders> findList(Integer pageNum, Integer pageSize, String orderNo, Long userId, Long merchantId, Integer status);

    /**
     * 创建订单
     * 从购物车中获取指定商家的商品，计算总金额，生成订单及订单明细，清空对应购物车
     *
     * @param userId     用户ID
     * @param merchantId 商家ID
     * @param addressId  收货地址ID
     * @param remark     订单备注
     * @return 创建成功的订单信息
     * @throws RuntimeException 购物车为空或地址不存在时抛出异常
     */
    Orders createOrder(Long userId, Long merchantId, Long addressId, String remark);

    /**
     * 支付订单（余额支付，需校验支付密码）
     * 将订单状态从待支付(0)变更为待接单(1)，记录支付时间
     *
     * @param id          订单ID
     * @param payPassword 用户支付密码（明文）
     * @throws RuntimeException 订单不存在、状态不正确、支付密码错误或余额不足时抛出
     */
    void payOrder(Long id, String payPassword);

    /**
     * 商家接单
     * 将订单状态从待接单(1)变更为已接单/制作中(2)
     *
     * @param id 订单ID
     * @throws RuntimeException 订单不存在或状态不正确时抛出异常
     */
    void acceptOrder(Long id);

    /**
     * 商家拒单
     * 将订单状态变更为已取消(5)，记录拒绝原因和取消时间
     *
     * @param id     订单ID
     * @param reason 拒绝原因
     * @throws RuntimeException 订单不存在或状态不正确时抛出异常
     */
    void rejectOrder(Long id, String reason);

    /**
     * 商家发起配送
     * 将订单状态从已接单(2)变更为配送中(3)，记录配送时间
     *
     * @param id 订单ID
     * @throws RuntimeException 订单不存在或状态不正确时抛出异常
     */
    void deliverOrder(Long id);

    /**
     * 完成订单
     * 将订单状态从配送中(3)变更为已完成(4)，记录完成时间
     *
     * @param id 订单ID
     * @throws RuntimeException 订单不存在或状态不正确时抛出异常
     */
    void completeOrder(Long id);

    /**
     * 标记订单为已评价
     */
    void markReviewed(Long orderId);

    /**
     * 取消订单
     * 将订单状态变更为已取消(5)，记录取消原因和取消时间
     *
     * @param id     订单ID
     * @param reason 取消原因
     * @throws RuntimeException 订单不存在或已完成/已取消时抛出异常
     */
    void cancelOrder(Long id, String reason);

    /**
     * 催单提醒
     * 标记订单为已催单状态（可用于通知商家加快处理）
     *
     * @param id 订单ID
     */
    void urgeOrder(Long id);

    /**
     * 统计订单总数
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
     * 统计今日订单数量
     *
     * @return 今日新增订单数
     */
    int countToday();

    /**
     * 统计所有已完成订单的总金额
     *
     * @return 订单总金额
     */
    double sumTotalAmount();

    /**
     * 统计近N天每天的订单数量
     * 用于数据统计图表展示
     *
     * @param days 统计的天数
     * @return 日期和对应订单数的列表
     */
    List<Map<String, Object>> countRecentDays(int days);

    /**
     * 按订单状态分组统计数量
     * 用于展示各状态订单的分布情况
     *
     * @return 各状态的订单数量列表
     */
    List<Map<String, Object>> countByStatusGroup();

    /**
     * 统计近N天每天的营业额
     * 用于数据统计图表展示
     *
     * @param days 统计的天数
     * @return 日期和对应营业额的列表
     */
    List<Map<String, Object>> sumRecentDays(int days);

    /**
     * 获取指定商家的统计信息
     * 包含订单数、营业额、评分等综合数据
     *
     * @param merchantId 商家ID
     * @return 商家统计数据
     */
    Map<String, Object> getMerchantStats(Long merchantId);

    /**
     * 统计指定商家近N天每天的订单数量
     *
     * @param merchantId 商家ID
     * @param days       统计的天数
     * @return 日期和对应订单数的列表
     */
    List<Map<String, Object>> countRecentDaysByMerchantId(Long merchantId, int days);

    /**
     * 统计指定商家近N天每天的营业额
     */
    List<Map<String, Object>> sumRecentDaysByMerchantId(Long merchantId, int days);
}
