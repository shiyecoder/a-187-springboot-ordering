package com.ordering.controller;

import com.ordering.common.Result;
import com.ordering.entity.UserBalanceLog;
import com.ordering.service.BalanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 余额相关接口
 *  - 查询余额
 *  - 充值（拟真支付：前端走"扫码支付"动画后调本接口）
 *  - 流水查询
 *  - 设置支付密码
 *  - 是否已设置支付密码
 */
@RestController
@RequestMapping("/api/balance")
public class BalanceController {

    @Autowired
    private BalanceService balanceService;

    /** 查询当前用户余额 + 是否已设置支付密码 */
    @GetMapping
    public Result<Map<String, Object>> getBalance(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        BigDecimal balance = balanceService.getBalance(userId);
        Map<String, Object> data = new HashMap<>();
        data.put("balance", balance);
        data.put("hasPayPassword", balanceService.hasPayPassword(userId));
        return Result.success(data);
    }

    /**
     * 充值
     * body: { amount: 100.00, loginPassword: "xxx" }
     */
    @PostMapping("/recharge")
    public Result<?> recharge(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        BigDecimal amount = new BigDecimal(params.get("amount").toString());
        String loginPassword = (String) params.get("loginPassword");
        balanceService.recharge(userId, amount, loginPassword);
        Map<String, Object> data = new HashMap<>();
        data.put("balance", balanceService.getBalance(userId));
        return Result.success("充值成功", data);
    }

    /**
     * 设置/重置支付密码
     * body: { payPassword: "123456", loginPassword: "xxx" }
     */
    @PutMapping("/pay-password")
    public Result<?> setPayPassword(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        balanceService.setPayPassword(userId, params.get("payPassword"), params.get("loginPassword"));
        return Result.success("支付密码设置成功", null);
    }

    /** 流水列表 */
    @GetMapping("/logs")
    public Result<List<UserBalanceLog>> getLogs(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(balanceService.getLogs(userId));
    }
}
