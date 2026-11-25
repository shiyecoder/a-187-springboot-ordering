package com.ordering.controller;

import com.ordering.common.PageResult;
import com.ordering.common.Result;
import com.ordering.entity.Merchant;
import com.ordering.entity.Orders;
import com.ordering.service.MerchantService;
import com.ordering.service.OrdersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 订单管理控制器
 * 提供订单的创建、查询和状态流转操作
 * 订单状态流转：待支付(0) → 待接单(1) → 已接单(2) → 配送中(3) → 已完成(4)
 * 用户可以创建订单、支付、确认收货和取消订单
 * 商家可以接单、拒单和标记配送
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrdersService ordersService;

    @Autowired
    private MerchantService merchantService;

    /**
     * 分页查询订单列表
     * 根据当前登录用户的类型自动过滤：
     * - 普通用户（userType=3）：只能查看自己的订单
     * - 商家用户（userType=2）：只能查看自己店铺的订单
     * - 管理员（userType=1）：可以查看所有订单
     *
     * @param pageNum    当前页码，默认为第1页
     * @param pageSize   每页条数，默认每页10条
     * @param orderNo    订单编号（模糊查询，可选）
     * @param userId     用户ID（可选，管理员筛选用）
     * @param merchantId 商家ID（可选，管理员筛选用）
     * @param status     订单状态（可选）
     * @param request    HTTP请求对象
     * @return 分页查询结果
     */
    @GetMapping
    public Result<PageResult<Orders>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long merchantId,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {

        Long currentUserId = (Long) request.getAttribute("userId");
        Integer userType = (Integer) request.getAttribute("userType");

        /* 普通用户(userType=1)只能查看自己的订单 */
        if (userType != null && userType == 1) {
            userId = currentUserId;
        }
        /* 商家用户(userType=2)只能查看自己店铺的订单 */
        if (userType != null && userType == 2) {
            Merchant merchant = merchantService.findByUserId(currentUserId);
            if (merchant != null) {
                merchantId = merchant.getId();
            }
        }

        PageResult<Orders> pageResult = ordersService.findList(pageNum, pageSize, orderNo, userId, merchantId, status);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询订单详情
     * 返回订单基本信息及其关联的订单明细列表
     *
     * @param id 订单ID
     * @return 订单详细信息（包含订单明细）
     */
    @GetMapping("/{id}")
    public Result<Orders> getById(@PathVariable Long id) {
        Orders order = ordersService.findById(id);
        return Result.success(order);
    }

    /**
     * 创建订单
     * 从当前用户在指定商家的购物车中获取商品，计算总金额后创建订单
     * 创建成功后自动清空对应商家的购物车
     *
     * @param params  订单参数，包含merchantId（商家ID）、addressId（收货地址ID）、remark（备注，可选）
     * @param request HTTP请求对象
     * @return 创建成功的订单信息
     */
    @PostMapping
    public Result<Orders> create(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Long merchantId = Long.valueOf(params.get("merchantId").toString());
        Long addressId = Long.valueOf(params.get("addressId").toString());
        String remark = params.get("remark") != null ? params.get("remark").toString() : "";

        Orders order = ordersService.createOrder(userId, merchantId, addressId, remark);
        return Result.success("下单成功", order);
    }

    /**
     * 余额支付订单
     * body: { payPassword: "xxx" }
     * 校验支付密码 -> 扣除余额 -> 订单状态 0 -> 1
     */
    @PutMapping("/{id}/pay")
    public Result<?> pay(@PathVariable Long id, @RequestBody(required = false) Map<String, String> params) {
        String payPassword = params != null ? params.get("payPassword") : null;
        ordersService.payOrder(id, payPassword);
        return Result.success("支付成功", null);
    }

    /**
     * 商家接单
     * 将订单状态从待接单(1)变更为已接单/制作中(2)
     *
     * @param id 订单ID
     * @return 操作结果
     */
    @PutMapping("/{id}/accept")
    public Result<?> accept(@PathVariable Long id) {
        ordersService.acceptOrder(id);
        return Result.success("接单成功", null);
    }

    /**
     * 商家拒单
     * 将订单状态变更为已取消(5)，需提供拒绝原因
     *
     * @param id     订单ID
     * @param params 包含reason（拒绝原因）
     * @return 操作结果
     */
    @PutMapping("/{id}/reject")
    public Result<?> reject(@PathVariable Long id, @RequestBody Map<String, String> params) {
        String reason = params.get("reason");
        ordersService.rejectOrder(id, reason);
        return Result.success("已拒单", null);
    }

    /**
     * 商家标记为配送中
     * 将订单状态从已接单(2)变更为配送中(3)
     *
     * @param id 订单ID
     * @return 操作结果
     */
    @PutMapping("/{id}/deliver")
    public Result<?> deliver(@PathVariable Long id) {
        ordersService.deliverOrder(id);
        return Result.success("已开始配送", null);
    }

    /**
     * 用户确认收货/完成订单
     * 将订单状态从配送中(3)变更为已完成(4)
     *
     * @param id 订单ID
     * @return 操作结果
     */
    @PutMapping("/{id}/complete")
    public Result<?> complete(@PathVariable Long id) {
        ordersService.completeOrder(id);
        return Result.success("已确认收货", null);
    }

    /**
     * 取消订单
     * 用户或商家取消未完成的订单，需提供取消原因
     *
     * @param id     订单ID
     * @param params 包含reason（取消原因）
     * @return 操作结果
     */
    @PutMapping("/{id}/cancel")
    public Result<?> cancel(@PathVariable Long id, @RequestBody Map<String, String> params) {
        String reason = params.get("reason");
        ordersService.cancelOrder(id, reason);
        return Result.success("订单已取消", null);
    }

    /**
     * 催单
     * 用户对正在处理中的订单进行催单提醒
     *
     * @param id 订单ID
     * @return 操作结果
     */
    @PutMapping("/{id}/urge")
    public Result<?> urge(@PathVariable Long id) {
        ordersService.urgeOrder(id);
        return Result.success("催单成功", null);
    }
}
