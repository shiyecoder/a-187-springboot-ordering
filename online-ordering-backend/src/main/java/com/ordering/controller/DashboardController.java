package com.ordering.controller;

import com.ordering.common.Result;
import com.ordering.entity.Merchant;
import com.ordering.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据看板控制器
 * 提供管理端和商家端的数据统计接口，用于首页仪表盘展示
 * 管理端展示全局统计数据，商家端展示当前商家的经营数据
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private MerchantService merchantService;

    @Autowired
    private OrdersService ordersService;

    @Autowired
    private DishService dishService;

    /**
     * 获取管理端仪表盘数据
     * 包含以下统计信息：
     * - 基础统计：用户总数、商家总数、订单总数、今日订单数、总营业额
     * - 订单状态分布：各状态订单数量（饼图数据）
     * - 近7天订单趋势：每日订单数量（折线图数据）
     * - 热销菜品排行：销量前10的菜品（柱状图数据）
     * - 热门商家排行：月销量前10的商家
     * - 用户增长趋势：近7天每日新增用户数
     * - 营业额趋势：近7天每日营业额
     *
     * @return 管理端仪表盘全部统计数据
     */
    @GetMapping("/admin")
    public Result<Map<String, Object>> adminDashboard() {
        Map<String, Object> data = new HashMap<>();

        /* 基础统计数据 */
        data.put("userCount", sysUserService.countTotal());
        data.put("merchantCount", merchantService.countTotal());
        data.put("orderCount", ordersService.countTotal());
        data.put("todayOrderCount", ordersService.countToday());
        data.put("totalAmount", ordersService.sumTotalAmount());

        /* 图表数据 */

        String[] statusNames = {"待支付", "待接单", "已接单", "配送中", "已完成", "已取消", "已退款"};
        List<Map<String, Object>> statusRaw = ordersService.countByStatusGroup();
        List<Map<String, Object>> orderStatusData = new ArrayList<>();
        for (Map<String, Object> item : statusRaw) {
            Map<String, Object> newItem = new HashMap<>();
            int statusCode = ((Number) item.get("status")).intValue();
            newItem.put("name", statusCode < statusNames.length ? statusNames[statusCode] : "状态" + statusCode);
            newItem.put("value", item.get("count"));
            orderStatusData.add(newItem);
        }
        data.put("orderStatusData", orderStatusData);

        data.put("recentOrderTrend", ordersService.countRecentDays(7));

        List<Map<String, Object>> topDishesRaw = dishService.findTopSales(10);
        List<Map<String, Object>> topDishes = new ArrayList<>();
        for (Map<String, Object> item : topDishesRaw) {
            Map<String, Object> newItem = new HashMap<>();
            newItem.put("name", item.get("dish_name"));
            newItem.put("value", item.get("sales"));
            topDishes.add(newItem);
        }
        data.put("topDishes", topDishes);

        List<Map<String, Object>> topMerchantsRaw = merchantService.findTopSales(10);
        List<Map<String, Object>> topMerchants = new ArrayList<>();
        for (Map<String, Object> item : topMerchantsRaw) {
            Map<String, Object> newItem = new HashMap<>();
            newItem.put("name", item.get("store_name"));
            newItem.put("value", item.get("monthly_sales"));
            topMerchants.add(newItem);
        }
        data.put("topMerchants", topMerchants);

        data.put("userTrend", sysUserService.countRecentDays(7));
        data.put("revenueTrend", ordersService.sumRecentDays(7));

        return Result.success(data);
    }

    /**
     * 获取商家端仪表盘数据
     * 根据当前登录的商家用户，查询其店铺的经营统计数据
     * 包含以下统计信息：
     * - 今日订单数、今日营业额
     * - 本月订单数、本月营业额
     * - 待处理订单数
     * - 近7天订单趋势
     * - 本店热销菜品排行
     *
     * @param request HTTP请求对象，从中获取当前登录用户的ID
     * @return 商家端仪表盘统计数据
     */
    @GetMapping("/merchant")
    public Result<Map<String, Object>> merchantDashboard(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Merchant merchant = merchantService.findByUserId(userId);

        if (merchant == null) {
            return Result.error("未找到商家信息");
        }

        Long merchantId = merchant.getId();

        /* 获取商家综合统计数据（包含今日/本月订单数和营业额、待处理订单数） */
        Map<String, Object> stats = ordersService.getMerchantStats(merchantId);
        Map<String, Object> data = new HashMap<>(stats);

        /* 近7天营业额趋势 */
        data.put("recentTrend", ordersService.sumRecentDaysByMerchantId(merchantId, 7));

        /* 本店热销菜品 */
        List<Map<String, Object>> merchantDishesRaw = dishService.findTopSalesByMerchantId(merchantId, 10);
        List<Map<String, Object>> merchantTopDishes = new ArrayList<>();
        for (Map<String, Object> item : merchantDishesRaw) {
            Map<String, Object> newItem = new HashMap<>();
            newItem.put("name", item.get("dish_name"));
            newItem.put("value", item.get("sales"));
            merchantTopDishes.add(newItem);
        }
        data.put("topDishes", merchantTopDishes);

        return Result.success(data);
    }
}
