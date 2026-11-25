package com.ordering.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ordering.common.PageResult;
import com.ordering.entity.Merchant;
import com.ordering.mapper.MerchantMapper;
import com.ordering.service.MerchantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 商家服务实现类
 * 实现商家信息的增删改查、入驻审核及统计分析功能
 * 审核通过后商家状态变为营业中，审核驳回则状态变为已关闭
 */
@Service
public class MerchantServiceImpl implements MerchantService {

    @Autowired
    private MerchantMapper merchantMapper;

    @Override
    public Merchant findById(Long id) {
        return merchantMapper.findById(id);
    }

    @Override
    public Merchant findByUserId(Long userId) {
        return merchantMapper.findByUserId(userId);
    }

    /**
     * 分页条件查询商家列表
     * 使用PageHelper插件实现物理分页
     */
    @Override
    public PageResult<Merchant> findList(Integer pageNum, Integer pageSize, String storeName, Integer status, Long userId) {
        PageHelper.startPage(pageNum, pageSize);
        List<Merchant> list = merchantMapper.findList(storeName, status, userId);
        PageInfo<Merchant> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public void save(Merchant merchant) {
        merchant.setCreateTime(new Date());
        merchant.setUpdateTime(new Date());
        merchantMapper.insert(merchant);
    }

    @Override
    public void update(Merchant merchant) {
        merchant.setUpdateTime(new Date());
        merchantMapper.update(merchant);
    }

    @Override
    public void deleteById(Long id) {
        merchantMapper.deleteById(id);
    }

    /**
     * 审核商家入驻申请
     * 更新商家状态：1-审核通过（营业中），3-审核驳回（已关闭）
     */
    @Override
    public void audit(Long id, Integer status) {
        Merchant merchant = new Merchant();
        merchant.setId(id);
        merchant.setStatus(status);
        merchant.setUpdateTime(new Date());
        merchantMapper.update(merchant);
    }

    @Override
    public int countTotal() {
        return merchantMapper.countTotal();
    }

    @Override
    public List<Map<String, Object>> findTopSales(int limit) {
        return merchantMapper.findTopSales(limit);
    }
}
