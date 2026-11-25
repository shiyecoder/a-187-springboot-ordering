package com.ordering.controller;

import com.ordering.common.PageResult;
import com.ordering.common.Result;
import com.ordering.entity.Dish;
import com.ordering.service.DishService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜品管理控制器
 * 提供菜品的增删改查及上下架操作
 * 商家可以管理自己店铺的菜品，用户可以浏览商家的在售菜品
 */
@RestController
@RequestMapping("/api/dishes")
public class DishController {

    @Autowired
    private DishService dishService;

    /**
     * 分页查询菜品列表
     * 支持按商家ID、分类ID、菜品名称和状态进行条件筛选
     *
     * @param pageNum    当前页码，默认为第1页
     * @param pageSize   每页条数，默认每页10条
     * @param merchantId 商家ID（可选）
     * @param categoryId 分类ID（可选）
     * @param dishName   菜品名称（模糊查询，可选）
     * @param status     菜品状态：0-下架，1-上架（可选）
     * @return 分页查询结果
     */
    @GetMapping
    public Result<PageResult<Dish>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long merchantId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String dishName,
            @RequestParam(required = false) Integer status) {
        PageResult<Dish> pageResult = dishService.findList(pageNum, pageSize, merchantId, categoryId, dishName, status);
        return Result.success(pageResult);
    }

    /**
     * 获取指定商家的所有菜品（不分页）
     * 用于前台用户浏览商家菜单时加载所有菜品
     *
     * @param merchantId 商家ID
     * @return 该商家的所有菜品列表
     */
    @GetMapping("/merchant/{merchantId}")
    public Result<List<Dish>> getByMerchantId(@PathVariable Long merchantId) {
        List<Dish> dishes = dishService.findByMerchantId(merchantId);
        return Result.success(dishes);
    }

    /**
     * 根据ID查询菜品详情
     *
     * @param id 菜品ID
     * @return 菜品详细信息
     */
    @GetMapping("/{id}")
    public Result<Dish> getById(@PathVariable Long id) {
        Dish dish = dishService.findById(id);
        return Result.success(dish);
    }

    /**
     * 创建新菜品
     *
     * @param dish 菜品信息，包含merchantId、categoryId、dishName、price等字段
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody Dish dish) {
        dishService.save(dish);
        return Result.success();
    }

    /**
     * 更新菜品信息
     *
     * @param id   菜品ID
     * @param dish 要更新的菜品信息
     * @return 操作结果
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody Dish dish) {
        dish.setId(id);
        dishService.update(dish);
        return Result.success();
    }

    /**
     * 切换菜品上下架状态
     * 上架状态的菜品对用户可见并可下单，下架状态的菜品不对用户展示
     *
     * @param id 菜品ID
     * @return 操作结果
     */
    @PutMapping("/{id}/status")
    public Result<?> toggleStatus(@PathVariable Long id) {
        Dish dish = dishService.findById(id);
        if (dish == null) {
            return Result.error("菜品不存在");
        }
        Dish updateDish = new Dish();
        updateDish.setId(id);
        updateDish.setStatus(dish.getStatus() == 1 ? 0 : 1);
        dishService.update(updateDish);
        return Result.success();
    }

    /**
     * 删除菜品
     *
     * @param id 菜品ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        dishService.deleteById(id);
        return Result.success();
    }
}
