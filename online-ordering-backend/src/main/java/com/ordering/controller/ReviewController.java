package com.ordering.controller;

import com.ordering.common.PageResult;
import com.ordering.common.Result;
import com.ordering.entity.Orders;
import com.ordering.entity.Review;
import com.ordering.service.OrdersService;
import com.ordering.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 评价管理控制器
 * 提供订单评价的发布、查询、商家回复和删除功能
 * 用户可在订单完成后对商家进行评价，商家可对评价进行回复
 */
@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private OrdersService ordersService;

    /**
     * 分页查询评价列表
     * 普通用户（userType=3）只能查看自己发布的评价
     * 管理员和商家可以按条件查询所有评价
     *
     * @param pageNum    当前页码，默认为第1页
     * @param pageSize   每页条数，默认每页10条
     * @param userId     评价用户ID（可选）
     * @param merchantId 被评价商家ID（可选）
     * @param rating     评分：1-5（可选）
     * @param request    HTTP请求对象
     * @return 分页查询结果
     */
    @GetMapping
    public Result<PageResult<Review>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long merchantId,
            @RequestParam(required = false) Integer rating,
            HttpServletRequest request) {

        Long currentUserId = (Long) request.getAttribute("userId");
        Integer userType = (Integer) request.getAttribute("userType");

        /* 普通用户(userType=1)只能查看自己的评价 */
        if (userType != null && userType == 1) {
            userId = currentUserId;
        }

        PageResult<Review> pageResult = reviewService.findList(pageNum, pageSize, userId, merchantId, rating);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询评价详情
     *
     * @param id 评价ID
     * @return 评价详细信息
     */
    @GetMapping("/{id}")
    public Result<Review> getById(@PathVariable Long id) {
        Review review = reviewService.findById(id);
        return Result.success(review);
    }

    /**
     * 发布评价
     * 用户对已完成的订单进行评价，系统自动从订单中获取商家信息
     *
     * @param review  评价信息，包含orderId（订单ID）、rating（评分）、content（评价内容）、images（图片，可选）
     * @param request HTTP请求对象
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody Review review, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        review.setUserId(userId);

        /* 从订单中获取商家ID */
        if (review.getOrderId() != null) {
            Orders order = ordersService.findById(review.getOrderId());
            if (order != null) {
                review.setMerchantId(order.getMerchantId());
            }
        }

        reviewService.save(review);
        // 标记订单已评价
        if (review.getOrderId() != null) {
            ordersService.markReviewed(review.getOrderId());
        }
        return Result.success();
    }

    /**
     * 商家回复评价
     *
     * @param id     评价ID
     * @param params 包含reply（回复内容）
     * @return 操作结果
     */
    @PutMapping("/{id}/reply")
    public Result<?> reply(@PathVariable Long id, @RequestBody Map<String, String> params) {
        String reply = params.get("reply");
        reviewService.reply(id, reply);
        return Result.success();
    }

    /**
     * 删除评价
     *
     * @param id 评价ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        reviewService.deleteById(id);
        return Result.success();
    }
}
