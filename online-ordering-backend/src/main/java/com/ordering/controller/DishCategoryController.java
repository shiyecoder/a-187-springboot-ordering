package com.ordering.controller;

import com.ordering.common.PageResult;
import com.ordering.common.Result;
import com.ordering.entity.DishCategory;
import com.ordering.service.DishCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜品分类管理控制器
 * 提供菜品分类的增删改查功能，每个商家可以独立管理自己的菜品分类
 * 分类用于将菜品按类别组织，如：热菜、凉菜、主食、饮品等
 */
@RestController
@RequestMapping("/api/categories")
public class DishCategoryController {

    @Autowired
    private DishCategoryService dishCategoryService;

    /**
     * 分页查询菜品分类列表
     * 支持按商家ID、状态和分类名称进行条件筛选
     *
     * @param pageNum      当前页码，默认为第1页
     * @param pageSize     每页条数，默认每页10条
     * @param merchantId   商家ID（可选）
     * @param status       分类状态：0-禁用，1-启用（可选）
     * @param categoryName 分类名称（模糊查询，可选）
     * @return 分页查询结果
     */
    @GetMapping
    public Result<PageResult<DishCategory>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long merchantId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String categoryName) {
        PageResult<DishCategory> pageResult = dishCategoryService.findList(pageNum, pageSize, merchantId, status, categoryName);
        return Result.success(pageResult);
    }

    /**
     * 获取指定商家的所有菜品分类（不分页）
     * 用于菜品管理时的分类下拉选择，或前台按分类浏览菜品
     *
     * @param merchantId 商家ID
     * @return 该商家的所有分类列表
     */
    @GetMapping("/merchant/{merchantId}")
    public Result<List<DishCategory>> getByMerchantId(@PathVariable Long merchantId) {
        List<DishCategory> categories = dishCategoryService.findByMerchantId(merchantId);
        return Result.success(categories);
    }

    /**
     * 根据ID查询分类详情
     *
     * @param id 分类ID
     * @return 分类详细信息
     */
    @GetMapping("/{id}")
    public Result<DishCategory> getById(@PathVariable Long id) {
        DishCategory category = dishCategoryService.findById(id);
        return Result.success(category);
    }

    /**
     * 创建菜品分类
     *
     * @param category 分类信息，包含merchantId、categoryName、sortOrder、status等字段
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody DishCategory category) {
        dishCategoryService.save(category);
        return Result.success();
    }

    /**
     * 更新菜品分类信息
     *
     * @param id       分类ID
     * @param category 要更新的分类信息
     * @return 操作结果
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody DishCategory category) {
        category.setId(id);
        dishCategoryService.update(category);
        return Result.success();
    }

    /**
     * 删除菜品分类
     * 删除前应确保该分类下没有关联的菜品
     *
     * @param id 分类ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        dishCategoryService.deleteById(id);
        return Result.success();
    }
}
