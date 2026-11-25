package com.ordering.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.ordering.entity.SysUser;
import com.ordering.entity.UserBalanceLog;
import com.ordering.mapper.SysUserMapper;
import com.ordering.mapper.UserBalanceLogMapper;
import com.ordering.service.BalanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 用户余额服务实现
 * 所有金额操作都在事务内完成，保证 sys_user.balance 和 user_balance_log 双写一致
 */
@Service
public class BalanceServiceImpl implements BalanceService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private UserBalanceLogMapper userBalanceLogMapper;

    @Override
    public BigDecimal getBalance(Long userId) {
        SysUser user = sysUserMapper.findById(userId);
        if (user == null || user.getBalance() == null) {
            return BigDecimal.ZERO;
        }
        return user.getBalance();
    }

    @Override
    @Transactional
    public void recharge(Long userId, BigDecimal amount, String loginPassword) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("充值金额必须大于0");
        }
        if (amount.compareTo(new BigDecimal("100000")) > 0) {
            throw new RuntimeException("单次充值不能超过 10 万元");
        }
        SysUser user = sysUserMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (loginPassword == null || !user.getPassword().equals(DigestUtil.md5Hex(loginPassword))) {
            throw new RuntimeException("登录密码错误");
        }

        BigDecimal current = user.getBalance() == null ? BigDecimal.ZERO : user.getBalance();
        BigDecimal after = current.add(amount);

        SysUser update = new SysUser();
        update.setId(userId);
        update.setBalance(after);
        update.setUpdateTime(new Date());
        sysUserMapper.update(update);

        UserBalanceLog log = new UserBalanceLog();
        log.setUserId(userId);
        log.setType(1);
        log.setAmount(amount);
        log.setBalanceAfter(after);
        log.setRemark("账户充值");
        userBalanceLogMapper.insert(log);
    }

    @Override
    @Transactional
    public void payByBalance(Long userId, BigDecimal amount, String payPassword, Long orderId) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("支付金额异常");
        }
        SysUser user = sysUserMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getPayPassword() == null || user.getPayPassword().isEmpty()) {
            throw new RuntimeException("您还未设置支付密码，请先到个人中心-账户与安全 设置");
        }
        if (payPassword == null || !user.getPayPassword().equals(DigestUtil.md5Hex(payPassword))) {
            throw new RuntimeException("支付密码错误");
        }
        BigDecimal current = user.getBalance() == null ? BigDecimal.ZERO : user.getBalance();
        if (current.compareTo(amount) < 0) {
            throw new RuntimeException("余额不足，请先充值");
        }
        BigDecimal after = current.subtract(amount);

        SysUser update = new SysUser();
        update.setId(userId);
        update.setBalance(after);
        update.setUpdateTime(new Date());
        sysUserMapper.update(update);

        UserBalanceLog log = new UserBalanceLog();
        log.setUserId(userId);
        log.setType(2);
        log.setAmount(amount.negate());
        log.setBalanceAfter(after);
        log.setRelatedOrderId(orderId);
        log.setRemark("订单支付");
        userBalanceLogMapper.insert(log);
    }

    @Override
    @Transactional
    public void refund(Long userId, BigDecimal amount, Long orderId, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        SysUser user = sysUserMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在，无法退款");
        }
        BigDecimal current = user.getBalance() == null ? BigDecimal.ZERO : user.getBalance();
        BigDecimal after = current.add(amount);

        SysUser update = new SysUser();
        update.setId(userId);
        update.setBalance(after);
        update.setUpdateTime(new Date());
        sysUserMapper.update(update);

        UserBalanceLog log = new UserBalanceLog();
        log.setUserId(userId);
        log.setType(3);
        log.setAmount(amount);
        log.setBalanceAfter(after);
        log.setRelatedOrderId(orderId);
        log.setRemark(remark != null ? remark : "订单退款");
        userBalanceLogMapper.insert(log);
    }

    @Override
    @Transactional
    public void setPayPassword(Long userId, String newPayPwd, String loginPassword) {
        if (newPayPwd == null || newPayPwd.length() < 6 || newPayPwd.length() > 20) {
            throw new RuntimeException("支付密码长度需为 6-20 位");
        }
        SysUser user = sysUserMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (loginPassword == null || !user.getPassword().equals(DigestUtil.md5Hex(loginPassword))) {
            throw new RuntimeException("登录密码错误，无法设置支付密码");
        }
        SysUser update = new SysUser();
        update.setId(userId);
        update.setPayPassword(DigestUtil.md5Hex(newPayPwd));
        update.setUpdateTime(new Date());
        sysUserMapper.update(update);
    }

    @Override
    public List<UserBalanceLog> getLogs(Long userId) {
        List<UserBalanceLog> list = userBalanceLogMapper.findByUserId(userId);
        for (UserBalanceLog log : list) {
            log.setTypeName(typeName(log.getType()));
        }
        return list;
    }

    @Override
    public boolean hasPayPassword(Long userId) {
        SysUser user = sysUserMapper.findById(userId);
        return user != null && user.getPayPassword() != null && !user.getPayPassword().isEmpty();
    }

    private String typeName(Integer type) {
        if (type == null) return "未知";
        switch (type) {
            case 1: return "充值";
            case 2: return "消费";
            case 3: return "退款";
            case 4: return "调整";
            default: return "未知";
        }
    }
}
