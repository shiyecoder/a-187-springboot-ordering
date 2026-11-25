package com.ordering.mapper;

import com.ordering.entity.Address;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 收货地址Mapper接口
 * 负责收货地址表（address）的数据库操作
 * 包含地址的增删改查以及默认地址管理功能
 */
@Mapper
public interface AddressMapper {

    /**
     * 根据地址ID查询地址信息
     *
     * @param id 地址ID
     * @return 地址信息，不存在则返回null
     */
    Address findById(Long id);

    /**
     * 根据用户ID查询其所有收货地址
     *
     * @param userId 用户ID
     * @return 该用户的地址列表
     */
    List<Address> findByUserId(Long userId);

    /**
     * 查询用户的默认收货地址
     *
     * @param userId 用户ID
     * @return 默认地址信息，不存在则返回null
     */
    Address findDefaultByUserId(Long userId);

    /**
     * 新增收货地址
     *
     * @param address 地址信息
     * @return 影响行数
     */
    int insert(Address address);

    /**
     * 更新地址信息
     * 仅更新非null字段
     *
     * @param address 地址信息
     * @return 影响行数
     */
    int update(Address address);

    /**
     * 根据ID删除地址
     *
     * @param id 地址ID
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 重置用户的所有地址为非默认
     * 在设置新的默认地址前调用，确保同一用户只有一个默认地址
     *
     * @param userId 用户ID
     * @return 影响行数
     */
    int resetDefault(Long userId);
}
