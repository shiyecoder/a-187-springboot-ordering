package com.ordering.controller;

import com.ordering.common.PageResult;
import com.ordering.common.Result;
import com.ordering.entity.Merchant;
import com.ordering.service.MerchantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 商家管理控制器
 * 提供商家信息的增删改查、审核等功能
 * 管理员可查看和审核所有商家，商家用户可管理自己的店铺信息
 */
@RestController
@RequestMapping("/api/merchants")
public class MerchantController {

    @Autowired
    private MerchantService merchantService;

    /**
     * 分页查询商家列表
     * 支持按店铺名称和状态进行条件筛选
     *
     * @param pageNum   当前页码，默认为第1页
     * @param pageSize  每页条数，默认每页10条
     * @param storeName 店铺名称（模糊查询，可选）
     * @param status    店铺状态：0-休息中，1-营业中，2-审核中，3-已关闭（可选）
     * @return 分页查询结果
     */
    @GetMapping
    public Result<PageResult<Merchant>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String storeName,
            @RequestParam(required = false) Integer status) {
        PageResult<Merchant> pageResult = merchantService.findList(pageNum, pageSize, storeName, status, null);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询商家详情
     *
     * @param id 商家ID
     * @return 商家详细信息
     */
    @GetMapping("/{id}")
    public Result<Merchant> getById(@PathVariable Long id) {
        Merchant merchant = merchantService.findById(id);
        return Result.success(merchant);
    }

    /**
     * 获取当前登录商家用户的店铺信息
     * 根据JWT令牌中的userId查询关联的商家信息，供商家端使用
     *
     * @param request HTTP请求对象
     * @return 当前商家用户的店铺信息
     */
    @GetMapping("/mine")
    public Result<Merchant> mine(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Merchant merchant = merchantService.findByUserId(userId);
        return Result.success(merchant);
    }

    /**
     * 更新商家信息
     * 修改店铺名称、地址、电话、营业时间等信息
     *
     * @param id       商家ID
     * @param merchant 要更新的商家信息
     * @return 操作结果
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody Merchant merchant) {
        merchant.setId(id);
        merchantService.update(merchant);
        return Result.success();
    }

    /**
     * 审核商家入驻申请
     * 管理员对新注册的商家进行审核，审核通过后商家即可正常营业
     *
     * @param id     商家ID
     * @param merchant 包含审核状态的对象，status：1-审核通过（营业中），3-审核驳回（已关闭）
     * @return 操作结果
     */
    @PutMapping("/{id}/audit")
    public Result<?> audit(@PathVariable Long id, @RequestBody Merchant merchant) {
        merchantService.audit(id, merchant.getStatus());
        return Result.success();
    }

    /**
     * 删除商家
     *
     * @param id 商家ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        merchantService.deleteById(id);
        return Result.success();
    }
}
