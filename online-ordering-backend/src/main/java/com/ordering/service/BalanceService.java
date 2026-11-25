package com.ordering.service;

import com.ordering.entity.UserBalanceLog;

import java.math.BigDecimal;
import java.util.List;

/**
 * 用户余额服务接口
 * 提供充值、扣款、退款等操作，所有变动都会记录流水
 */
public interface BalanceService {

    /**
     * 获取用户当前余额（不存在则返回 0）
     */
    BigDecimal getBalance(Long userId);

    /**
     * 充值（需校验登录密码）
     *
     * @param userId        用户ID
     * @param amount        充值金额（必须大于0）
     * @param loginPassword 登录密码（明文，用于身份确认）
     */
    void recharge(Long userId, BigDecimal amount, String loginPassword);

    /**
     * 支付扣款（需校验支付密码 + 余额充足）
     *
     * @param userId      用户ID
     * @param amount      扣款金额
     * @param payPassword 支付密码（明文）
     * @param orderId     关联订单ID（用于流水）
     */
    void payByBalance(Long userId, BigDecimal amount, String payPassword, Long orderId);

    /**
     * 退款（订单取消/拒单时回退余额，无需密码）
     *
     * @param userId  用户ID
     * @param amount  退款金额
     * @param orderId 关联订单ID
     * @param remark  退款说明
     */
    void refund(Long userId, BigDecimal amount, Long orderId, String remark);

    /**
     * 设置/重置支付密码（需校验登录密码）
     *
     * @param userId        用户ID
     * @param newPayPwd     新支付密码（明文，6-20位）
     * @param loginPassword 登录密码（明文，二次确认身份）
     */
    void setPayPassword(Long userId, String newPayPwd, String loginPassword);

    /**
     * 查询用户余额流水
     */
    List<UserBalanceLog> getLogs(Long userId);

    /**
     * 用户是否已设置支付密码
     */
    boolean hasPayPassword(Long userId);
}
