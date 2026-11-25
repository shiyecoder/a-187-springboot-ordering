package com.ordering.mapper;

import com.ordering.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 订单明细Mapper接口
 * 负责订单明细表（order_item）的数据库操作
 * 包含订单明细的查询、单条新增和批量新增功能
 */
@Mapper
public interface OrderItemMapper {

    /**
     * 根据订单ID查询订单明细列表
     * 按创建时间升序排列
     *
     * @param orderId 订单ID
     * @return 该订单的明细列表
     */
    List<OrderItem> findByOrderId(Long orderId);

    /**
     * 批量新增订单明细
     * 下单时一次性插入所有菜品明细
     *
     * @param items 订单明细列表
     * @return 影响行数
     */
    int insertBatch(List<OrderItem> items);

    /**
     * 新增单条订单明细
     *
     * @param item 订单明细信息
     * @return 影响行数
     */
    int insert(OrderItem item);
}
