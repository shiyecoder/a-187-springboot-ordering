package com.ordering.service;

import com.ordering.entity.Address;

import java.util.List;

/**
 * 收货地址服务接口
 * 提供收货地址管理的业务逻辑操作，包括地址的增删改查及默认地址设置功能
 */
public interface AddressService {

    /**
     * 根据ID查询地址信息
     *
     * @param id 地址ID
     * @return 地址信息，不存在则返回null
     */
    Address findById(Long id);

    /**
     * 根据用户ID查询其所有收货地址
     *
     * @param userId 用户ID
     * @return 该用户的所有收货地址列表
     */
    List<Address> findByUserId(Long userId);

    /**
     * 根据用户ID查询其默认收货地址
     *
     * @param userId 用户ID
     * @return 默认收货地址，不存在则返回null
     */
    Address findDefaultByUserId(Long userId);

    /**
     * 新增收货地址
     *
     * @param address 地址信息
     */
    void save(Address address);

    /**
     * 更新收货地址信息
     *
     * @param address 地址信息（需包含地址ID）
     */
    void update(Address address);

    /**
     * 根据ID删除收货地址
     *
     * @param id 地址ID
     */
    void deleteById(Long id);

    /**
     * 设置默认收货地址
     * 先将该用户的所有地址设为非默认，再将指定地址设为默认
     *
     * @param id     地址ID
     * @param userId 用户ID
     */
    void setDefault(Long id, Long userId);
}
