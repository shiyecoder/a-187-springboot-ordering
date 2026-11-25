package com.ordering.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ordering.common.PageResult;
import com.ordering.entity.*;
import com.ordering.mapper.*;
import com.ordering.service.OrdersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 订单服务实现类
 * 实现订单的完整生命周期管理，包括创建、支付、接单、配送、完成、取消等状态流转
 * 订单创建时从购物车获取商品信息，自动计算金额并生成唯一订单编号
 * 订单编号格式：ORD + 时间戳毫秒数 + 4位随机数字
 */
@Service
public class OrdersServiceImpl implements OrdersService {

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private AddressMapper addressMapper;

    @Autowired
    private MerchantMapper merchantMapper;

    @Autowired
    private com.ordering.service.BalanceService balanceService;

    @Override
    public Orders findById(Long id) {
        Orders order = ordersMapper.findById(id);
        if (order != null) {
            List<OrderItem> items = orderItemMapper.findByOrderId(id);
            order.setOrderItems(items);
        }
        return order;
    }

    @Override
    public Orders findByOrderNo(String orderNo) {
        return ordersMapper.findByOrderNo(orderNo);
    }

    /**
     * 分页条件查询订单列表
     * 使用PageHelper插件实现物理分页
     */
    @Override
    public PageResult<Orders> findList(Integer pageNum, Integer pageSize, String orderNo, Long userId, Long merchantId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Orders> list = ordersMapper.findList(orderNo, userId, merchantId, status);
        PageInfo<Orders> pageInfo = new PageInfo<>(list);
        // 列表也带上订单明细，方便前端展示
        for (Orders o : pageInfo.getList()) {
            List<OrderItem> items = orderItemMapper.findByOrderId(o.getId());
            o.setOrderItems(items);
        }
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 创建订单
     * 处理流程：
     * 1. 获取用户在指定商家的购物车商品
     * 2. 查询收货地址信息（快照保存到订单）
     * 3. 遍历购物车计算总金额，构建订单明细
     * 4. 生成唯一订单编号，创建订单记录
     * 5. 批量插入订单明细
     * 6. 更新菜品销量
     * 7. 清空对应购物车
     */
    @Override
    @Transactional
    public Orders createOrder(Long userId, Long merchantId, Long addressId, String remark) {
        List<Cart> cartList = cartMapper.findByUserId(userId);
        // 筛选出指定商家的购物车项
        cartList.removeIf(c -> !merchantId.equals(c.getMerchantId()));
        if (cartList == null || cartList.isEmpty()) {
            throw new RuntimeException("购物车为空，无法下单");
        }

        Address address = addressMapper.findById(addressId);
        if (address == null) {
            throw new RuntimeException("收货地址不存在");
        }

        Merchant merchant = merchantMapper.findById(merchantId);
        double totalAmount = 0;
        List<OrderItem> orderItems = new ArrayList<>();

        for (Cart cart : cartList) {
            Dish dish = dishMapper.findById(cart.getDishId());
            if (dish == null) {
                continue;
            }
            OrderItem item = new OrderItem();
            item.setDishId(dish.getId());
            item.setDishName(dish.getDishName());
            item.setDishImage(dish.getImage());
            item.setPrice(dish.getPrice());
            item.setQuantity(cart.getQuantity());
            item.setSubtotal(dish.getPrice() * cart.getQuantity());
            item.setCreateTime(new Date());
            orderItems.add(item);
            totalAmount += item.getSubtotal();

            // 累加菜品销量
            Dish updateDish = new Dish();
            updateDish.setId(dish.getId());
            updateDish.setSales((dish.getSales() != null ? dish.getSales() : 0) + cart.getQuantity());
            dishMapper.update(updateDish);
        }

        // 校验起送价
        double minPrice = (merchant != null && merchant.getMinPrice() != null) ? merchant.getMinPrice() : 0;
        if (totalAmount < minPrice) {
            throw new RuntimeException("未达到起送价 ¥" + minPrice + "，还需消费 ¥"
                    + String.format("%.2f", minPrice - totalAmount));
        }

        // 生成订单编号：ORD + 时间戳 + 4位随机数
        String orderNo = "ORD" + System.currentTimeMillis() + String.format("%04d", new Random().nextInt(10000));

        double deliveryFee = (merchant != null && merchant.getDeliveryFee() != null) ? merchant.getDeliveryFee() : 0;

        Orders order = new Orders();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setMerchantId(merchantId);
        order.setAddressId(addressId);
        order.setTotalAmount(totalAmount);
        order.setDeliveryFee(deliveryFee);
        order.setPayAmount(totalAmount + deliveryFee);
        order.setStatus(0);
        order.setRemark(remark);
        order.setContactName(address.getContactName());
        order.setContactPhone(address.getContactPhone());
        order.setDeliveryAddress(address.getAddress() + (address.getDetailAddress() != null ? address.getDetailAddress() : ""));
        order.setCreateTime(new Date());
        order.setUpdateTime(new Date());
        ordersMapper.insert(order);

        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
        }
        if (!orderItems.isEmpty()) {
            orderItemMapper.insertBatch(orderItems);
        }

        cartMapper.deleteByUserIdAndMerchantId(userId, merchantId);

        order.setOrderItems(orderItems);
        return order;
    }

    /**
     * 支付订单：余额支付
     * 流程：校验状态 -> 校验支付密码 + 扣款（BalanceService）-> 订单状态 0 -> 1
     */
    @Override
    @Transactional
    public void payOrder(Long id, String payPassword) {
        Orders order = ordersMapper.findById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new RuntimeException("订单状态异常，无法支付");
        }
        java.math.BigDecimal payAmount = order.getPayAmount() != null
                ? java.math.BigDecimal.valueOf(order.getPayAmount())
                : java.math.BigDecimal.ZERO;
        // 余额扣款（内部会校验支付密码、余额、记录流水）
        balanceService.payByBalance(order.getUserId(), payAmount, payPassword, id);

        Orders updateOrder = new Orders();
        updateOrder.setId(id);
        updateOrder.setStatus(1);
        updateOrder.setPayTime(new Date());
        updateOrder.setUpdateTime(new Date());
        ordersMapper.update(updateOrder);
    }

    /**
     * 商家接单
     * 状态：待接单(1) -> 已接单/制作中(2)
     */
    @Override
    public void acceptOrder(Long id) {
        Orders order = ordersMapper.findById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new RuntimeException("订单状态异常，无法接单");
        }
        Orders updateOrder = new Orders();
        updateOrder.setId(id);
        updateOrder.setStatus(2);
        updateOrder.setUpdateTime(new Date());
        ordersMapper.update(updateOrder);
    }

    /**
     * 商家拒单
     * 状态：待接单(1) -> 已取消(5)，记录拒绝原因和取消时间
     * 已支付订单需要同步退款
     */
    @Override
    @Transactional
    public void rejectOrder(Long id, String reason) {
        Orders order = ordersMapper.findById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new RuntimeException("订单状态异常，无法拒单");
        }
        Orders updateOrder = new Orders();
        updateOrder.setId(id);
        updateOrder.setStatus(5);
        updateOrder.setCancelReason(reason);
        updateOrder.setCancelTime(new Date());
        updateOrder.setUpdateTime(new Date());
        ordersMapper.update(updateOrder);
        // 已支付的订单需要退款（status=1 表示已支付待接单）
        refundIfNeeded(order, "商家拒单退款");
    }

    /**
     * 开始配送
     * 状态：已接单(2) -> 配送中(3)，记录配送时间
     */
    @Override
    public void deliverOrder(Long id) {
        Orders order = ordersMapper.findById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 2) {
            throw new RuntimeException("订单状态异常，无法配送");
        }
        Orders updateOrder = new Orders();
        updateOrder.setId(id);
        updateOrder.setStatus(3);
        updateOrder.setDeliveryTime(new Date());
        updateOrder.setUpdateTime(new Date());
        ordersMapper.update(updateOrder);
    }

    /**
     * 完成订单
     * 状态：配送中(3) -> 已完成(4)，记录完成时间
     */
    @Override
    public void completeOrder(Long id) {
        Orders order = ordersMapper.findById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 3) {
            throw new RuntimeException("订单状态异常，无法完成");
        }
        Orders updateOrder = new Orders();
        updateOrder.setId(id);
        updateOrder.setStatus(4);
        updateOrder.setCompleteTime(new Date());
        updateOrder.setUpdateTime(new Date());
        ordersMapper.update(updateOrder);
    }

    /**
     * 取消订单
     * 仅未完成(状态0-3)的订单可以取消，记录取消原因和取消时间
     * 已支付的需要同步退款
     */
    @Override
    @Transactional
    public void cancelOrder(Long id, String reason) {
        Orders order = ordersMapper.findById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() >= 4) {
            throw new RuntimeException("订单已完成或已取消，无法再次取消");
        }
        Orders updateOrder = new Orders();
        updateOrder.setId(id);
        updateOrder.setStatus(5);
        updateOrder.setCancelReason(reason);
        updateOrder.setCancelTime(new Date());
        updateOrder.setUpdateTime(new Date());
        ordersMapper.update(updateOrder);
        refundIfNeeded(order, "用户取消订单退款");
    }

    /**
     * 已支付订单退款
     * 当订单状态 >= 1（支付后）且未退款时调用
     */
    private void refundIfNeeded(Orders order, String remark) {
        if (order.getStatus() != null && order.getStatus() >= 1
                && (order.getRefunded() == null || order.getRefunded() == 0)) {
            java.math.BigDecimal payAmount = order.getPayAmount() != null
                    ? java.math.BigDecimal.valueOf(order.getPayAmount())
                    : java.math.BigDecimal.ZERO;
            if (payAmount.compareTo(java.math.BigDecimal.ZERO) > 0) {
                balanceService.refund(order.getUserId(), payAmount, order.getId(), remark);
                Orders refundUpdate = new Orders();
                refundUpdate.setId(order.getId());
                refundUpdate.setStatus(6);
                refundUpdate.setRefunded(1);
                refundUpdate.setUpdateTime(new Date());
                ordersMapper.update(refundUpdate);
            }
        }
    }

    @Override
    public void markReviewed(Long orderId) {
        Orders update = new Orders();
        update.setId(orderId);
        update.setReviewed(1);
        update.setUpdateTime(new Date());
        ordersMapper.update(update);
    }

    /**
     * 用户催单
     * - 仅在订单处于"待接单(1) / 已接单制作中(2) / 配送中(3)"时允许
     * - 60 秒内不可重复催单，避免刷接口
     * - 累加催单次数 + 更新 last_urge_time，商家端可见红色提醒徽章
     */
    @Override
    @Transactional
    public void urgeOrder(Long id) {
        Orders order = ordersMapper.findById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        Integer st = order.getStatus();
        if (st == null || st < 1 || st > 3) {
            throw new RuntimeException("当前订单状态无需催单");
        }
        Date now = new Date();
        if (order.getLastUrgeTime() != null
                && now.getTime() - order.getLastUrgeTime().getTime() < 60_000L) {
            throw new RuntimeException("操作太频繁，请 1 分钟后再催单");
        }

        Orders update = new Orders();
        update.setId(id);
        update.setUrgeCount((order.getUrgeCount() == null ? 0 : order.getUrgeCount()) + 1);
        update.setLastUrgeTime(now);
        update.setUpdateTime(now);
        ordersMapper.update(update);
    }

    @Override
    public int countTotal() {
        return ordersMapper.countTotal();
    }

    @Override
    public int countByStatus(Integer status) {
        return ordersMapper.countByStatus(status);
    }

    @Override
    public int countToday() {
        return ordersMapper.countToday();
    }

    @Override
    public double sumTotalAmount() {
        return ordersMapper.sumTotalAmount();
    }

    @Override
    public List<Map<String, Object>> countRecentDays(int days) {
        return ordersMapper.countRecentDays(days);
    }

    @Override
    public List<Map<String, Object>> countByStatusGroup() {
        return ordersMapper.countByStatusGroup();
    }

    @Override
    public List<Map<String, Object>> sumRecentDays(int days) {
        return ordersMapper.sumRecentDays(days);
    }

    @Override
    public Map<String, Object> getMerchantStats(Long merchantId) {
        return ordersMapper.getMerchantStats(merchantId);
    }

    @Override
    public List<Map<String, Object>> countRecentDaysByMerchantId(Long merchantId, int days) {
        return ordersMapper.countRecentDaysByMerchantId(merchantId, days);
    }

    @Override
    public List<Map<String, Object>> sumRecentDaysByMerchantId(Long merchantId, int days) {
        return ordersMapper.sumRecentDaysByMerchantId(merchantId, days);
    }
}
