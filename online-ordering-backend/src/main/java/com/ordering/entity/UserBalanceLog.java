package com.ordering.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户余额流水实体
 * 对应数据库表：user_balance_log
 * type: 1-充值 2-消费(支付) 3-退款 4-管理员调整
 */
public class UserBalanceLog implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 流水ID */
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 流水类型: 1-充值 2-消费 3-退款 4-调整 */
    private Integer type;

    /** 变动金额（正：增加；负：减少） */
    private BigDecimal amount;

    /** 变动后余额 */
    private BigDecimal balanceAfter;

    /** 关联订单ID（消费/退款时填写） */
    private Long relatedOrderId;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private Date createTime;

    /** 流水类型描述（非数据库字段，前端展示） */
    private String typeName;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Integer getType() { return type; }
    public void setType(Integer type) { this.type = type; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public BigDecimal getBalanceAfter() { return balanceAfter; }
    public void setBalanceAfter(BigDecimal balanceAfter) { this.balanceAfter = balanceAfter; }
    public Long getRelatedOrderId() { return relatedOrderId; }
    public void setRelatedOrderId(Long relatedOrderId) { this.relatedOrderId = relatedOrderId; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public String getTypeName() { return typeName; }
    public void setTypeName(String typeName) { this.typeName = typeName; }
}
