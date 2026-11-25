package com.ordering.controller;

import com.ordering.common.Result;
import com.ordering.entity.Address;
import com.ordering.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 收货地址控制器
 * 提供用户收货地址的增删改查及设置默认地址功能
 * 每个用户可以维护多个收货地址，并指定其中一个作为默认地址
 */
@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    @Autowired
    private AddressService addressService;

    /**
     * 获取当前用户的所有收货地址
     *
     * @param request HTTP请求对象，从中获取当前登录用户的ID
     * @return 当前用户的收货地址列表
     */
    @GetMapping
    public Result<List<Address>> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Address> addresses = addressService.findByUserId(userId);
        return Result.success(addresses);
    }

    /**
     * 根据ID查询地址详情
     *
     * @param id 地址ID
     * @return 地址详细信息
     */
    @GetMapping("/{id}")
    public Result<Address> getById(@PathVariable Long id) {
        Address address = addressService.findById(id);
        return Result.success(address);
    }

    /**
     * 创建新的收货地址
     * 自动关联当前登录用户的ID
     *
     * @param address 地址信息，包含contactName、contactPhone、address、detailAddress等字段
     * @param request HTTP请求对象
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody Address address, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        address.setUserId(userId);
        addressService.save(address);
        return Result.success();
    }

    /**
     * 更新收货地址信息
     *
     * @param id      地址ID
     * @param address 要更新的地址信息
     * @return 操作结果
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody Address address) {
        address.setId(id);
        addressService.update(address);
        return Result.success();
    }

    /**
     * 删除收货地址
     *
     * @param id 地址ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        addressService.deleteById(id);
        return Result.success();
    }

    /**
     * 设置默认收货地址
     * 将指定地址设为默认，同时取消该用户其他地址的默认状态
     * 下单时默认选中此地址
     *
     * @param id      地址ID
     * @param request HTTP请求对象
     * @return 操作结果
     */
    @PutMapping("/{id}/default")
    public Result<?> setDefault(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        addressService.setDefault(id, userId);
        return Result.success();
    }
}
