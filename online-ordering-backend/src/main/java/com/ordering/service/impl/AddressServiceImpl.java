package com.ordering.service.impl;

import com.ordering.entity.Address;
import com.ordering.mapper.AddressMapper;
import com.ordering.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 收货地址服务实现类
 * 实现收货地址的增删改查及默认地址设置功能
 * 设置默认地址采用先重置后设置的策略，确保每个用户仅有一个默认地址
 */
@Service
public class AddressServiceImpl implements AddressService {

    @Autowired
    private AddressMapper addressMapper;

    @Override
    public Address findById(Long id) {
        return addressMapper.findById(id);
    }

    @Override
    public List<Address> findByUserId(Long userId) {
        return addressMapper.findByUserId(userId);
    }

    @Override
    public Address findDefaultByUserId(Long userId) {
        return addressMapper.findDefaultByUserId(userId);
    }

    @Override
    public void save(Address address) {
        address.setCreateTime(new Date());
        address.setUpdateTime(new Date());
        addressMapper.insert(address);
    }

    @Override
    public void update(Address address) {
        address.setUpdateTime(new Date());
        addressMapper.update(address);
    }

    @Override
    public void deleteById(Long id) {
        addressMapper.deleteById(id);
    }

    /**
     * 设置默认收货地址
     * 先将该用户所有地址的isDefault重置为0（非默认），再将指定地址设为默认(1)
     * 保证每个用户始终只有一个默认地址
     */
    @Override
    @Transactional
    public void setDefault(Long id, Long userId) {
        addressMapper.resetDefault(userId);
        Address address = new Address();
        address.setId(id);
        address.setIsDefault(1);
        address.setUpdateTime(new Date());
        addressMapper.update(address);
    }
}
