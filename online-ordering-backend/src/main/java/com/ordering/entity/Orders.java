package com.ordering.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 订单实体类
 * 对应数据库表：orders
 * 用于存储用户下单的订单主体信息，包含订单状态流转、金额、配送等数据
 */
public class Orders implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 订单ID，主键，自增 */
    private Long id;

    /** 订单编号，系统生成的唯一订单号 */
    private String orderNo;

    /** 下单用户ID，对应sys_user表的id */
    private Long userId;

    /** 商家ID，对应merchant表的id */
    private Long merchantId;

    /** 收货地址ID，对应address表的id */
    private Long addressId;

    /** 订单总金额（元），菜品金额合计 */
    private Double totalAmount;

    /** 配送费（元） */
    private Double deliveryFee;

    /** 实付金额（元），总金额 + 配送费 - 优惠 */
    private Double payAmount;

    /** 订单状态：0-待支付，1-待接单，2-已接单/制作中，3-配送中，4-已完成，5-已取消 */
    private Integer status;

    /** 是否已评价：0-否 1-是 */
    private Integer reviewed;

    /** 是否已退款：0-否 1-是 */
    private Integer refunded;

    /** 用户催单次数 */
    private Integer urgeCount;

    /** 最近一次催单时间 */
    private Date lastUrgeTime;

    /** 支付时间 */
    private Date payTime;

    /** 发货/开始配送时间 */
    private Date deliveryTime;

    /** 订单完成时间 */
    private Date completeTime;

    /** 订单取消时间 */
    private Date cancelTime;

    /** 取消原因 */
    private String cancelReason;

    /** 订单备注，用户下单时的特殊要求 */
    private String remark;

    /** 收货人姓名（下单时快照） */
    private String contactName;

    /** 收货人电话（下单时快照） */
    private String contactPhone;

    /** 收货地址（下单时快照） */
    private String deliveryAddress;

    /** 创建时间（下单时间） */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 下单用户名（非数据库字段，来源于sys_user表，用于展示） */
    private String username;

    /** 商家名称（非数据库字段，来源于merchant表，用于展示） */
    private String merchantName;

    /** 订单明细列表（非数据库字段，关联order_item表的数据） */
    private List<OrderItem> orderItems;

    /**
     * 无参构造方法
     */
    public Orders() {
    }

    /**
     * 获取订单ID
     *
     * @return 订单ID
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置订单ID
     *
     * @param id 订单ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取订单编号
     *
     * @return 订单编号
     */
    public String getOrderNo() {
        return orderNo;
    }

    /**
     * 设置订单编号
     *
     * @param orderNo 订单编号
     */
    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    /**
     * 获取下单用户ID
     *
     * @return 用户ID
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置下单用户ID
     *
     * @param userId 用户ID
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 获取商家ID
     *
     * @return 商家ID
     */
    public Long getMerchantId() {
        return merchantId;
    }

    /**
     * 设置商家ID
     *
     * @param merchantId 商家ID
     */
    public void setMerchantId(Long merchantId) {
        this.merchantId = merchantId;
    }

    /**
     * 获取收货地址ID
     *
     * @return 地址ID
     */
    public Long getAddressId() {
        return addressId;
    }

    /**
     * 设置收货地址ID
     *
     * @param addressId 地址ID
     */
    public void setAddressId(Long addressId) {
        this.addressId = addressId;
    }

    /**
     * 获取订单总金额
     *
     * @return 总金额（元）
     */
    public Double getTotalAmount() {
        return totalAmount;
    }

    /**
     * 设置订单总金额
     *
     * @param totalAmount 总金额（元）
     */
    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    /**
     * 获取配送费
     *
     * @return 配送费（元）
     */
    public Double getDeliveryFee() {
        return deliveryFee;
    }

    /**
     * 设置配送费
     *
     * @param deliveryFee 配送费（元）
     */
    public void setDeliveryFee(Double deliveryFee) {
        this.deliveryFee = deliveryFee;
    }

    /**
     * 获取实付金额
     *
     * @return 实付金额（元）
     */
    public Double getPayAmount() {
        return payAmount;
    }

    /**
     * 设置实付金额
     *
     * @param payAmount 实付金额（元）
     */
    public void setPayAmount(Double payAmount) {
        this.payAmount = payAmount;
    }

    /**
     * 获取订单状态
     *
     * @return 状态：0-待支付，1-待接单，2-已接单/制作中，3-配送中，4-已完成，5-已取消
     */
    public Integer getStatus() {
        return status;
    }

    /**
     * 设置订单状态
     *
     * @param status 状态：0-待支付，1-待接单，2-已接单/制作中，3-配送中，4-已完成，5-已取消
     */
    public void setStatus(Integer status) {
        this.status = status;
    }

    /**
     * 获取支付时间
     *
     * @return 支付时间
     */
    public Date getPayTime() {
        return payTime;
    }

    /**
     * 设置支付时间
     *
     * @param payTime 支付时间
     */
    public void setPayTime(Date payTime) {
        this.payTime = payTime;
    }

    /**
     * 获取配送时间
     *
     * @return 开始配送的时间
     */
    public Date getDeliveryTime() {
        return deliveryTime;
    }

    /**
     * 设置配送时间
     *
     * @param deliveryTime 开始配送的时间
     */
    public void setDeliveryTime(Date deliveryTime) {
        this.deliveryTime = deliveryTime;
    }

    /**
     * 获取完成时间
     *
     * @return 订单完成时间
     */
    public Date getCompleteTime() {
        return completeTime;
    }

    /**
     * 设置完成时间
     *
     * @param completeTime 订单完成时间
     */
    public void setCompleteTime(Date completeTime) {
        this.completeTime = completeTime;
    }

    /**
     * 获取取消时间
     *
     * @return 订单取消时间
     */
    public Date getCancelTime() {
        return cancelTime;
    }

    /**
     * 设置取消时间
     *
     * @param cancelTime 订单取消时间
     */
    public void setCancelTime(Date cancelTime) {
        this.cancelTime = cancelTime;
    }

    /**
     * 获取取消原因
     *
     * @return 取消原因
     */
    public String getCancelReason() {
        return cancelReason;
    }

    /**
     * 设置取消原因
     *
     * @param cancelReason 取消原因
     */
    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
    }

    /**
     * 获取订单备注
     *
     * @return 订单备注
     */
    public String getRemark() {
        return remark;
    }

    /**
     * 设置订单备注
     *
     * @param remark 订单备注
     */
    public void setRemark(String remark) {
        this.remark = remark;
    }

    /**
     * 获取收货人姓名
     *
     * @return 收货人姓名
     */
    public String getContactName() {
        return contactName;
    }

    /**
     * 设置收货人姓名
     *
     * @param contactName 收货人姓名
     */
    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    /**
     * 获取收货人电话
     *
     * @return 收货人电话
     */
    public String getContactPhone() {
        return contactPhone;
    }

    /**
     * 设置收货人电话
     *
     * @param contactPhone 收货人电话
     */
    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    /**
     * 获取收货地址
     *
     * @return 收货地址
     */
    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    /**
     * 设置收货地址
     *
     * @param deliveryAddress 收货地址
     */
    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    /**
     * 获取创建时间
     *
     * @return 创建时间（下单时间）
     */
    public Date getCreateTime() {
        return createTime;
    }

    /**
     * 设置创建时间
     *
     * @param createTime 创建时间（下单时间）
     */
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 获取更新时间
     *
     * @return 更新时间
     */
    public Date getUpdateTime() {
        return updateTime;
    }

    /**
     * 设置更新时间
     *
     * @param updateTime 更新时间
     */
    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 获取下单用户名（非数据库字段）
     *
     * @return 用户名
     */
    public String getUsername() {
        return username;
    }

    /**
     * 设置下单用户名（非数据库字段）
     *
     * @param username 用户名
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * 获取商家名称（非数据库字段）
     *
     * @return 商家名称
     */
    public String getMerchantName() {
        return merchantName;
    }

    /**
     * 设置商家名称（非数据库字段）
     *
     * @param merchantName 商家名称
     */
    public void setMerchantName(String merchantName) {
        this.merchantName = merchantName;
    }

    /**
     * 获取订单明细列表（非数据库字段）
     *
     * @return 订单明细列表
     */
    public List<OrderItem> getOrderItems() {
        return orderItems;
    }

    /**
     * 设置订单明细列表（非数据库字段）
     *
     * @param orderItems 订单明细列表
     */
    public void setOrderItems(List<OrderItem> orderItems) {
        this.orderItems = orderItems;
    }

    /**
     * 获取是否已评价
     */
    public Integer getReviewed() {
        return reviewed;
    }

    /**
     * 设置是否已评价
     */
    public void setReviewed(Integer reviewed) {
        this.reviewed = reviewed;
    }

    /**
     * 获取是否已退款
     */
    public Integer getRefunded() {
        return refunded;
    }

    /**
     * 设置是否已退款
     */
    public void setRefunded(Integer refunded) {
        this.refunded = refunded;
    }

    /**
     * 获取用户催单次数
     */
    public Integer getUrgeCount() {
        return urgeCount;
    }

    /**
     * 设置用户催单次数
     */
    public void setUrgeCount(Integer urgeCount) {
        this.urgeCount = urgeCount;
    }

    /**
     * 获取最近一次催单时间
     */
    public Date getLastUrgeTime() {
        return lastUrgeTime;
    }

    /**
     * 设置最近一次催单时间
     */
    public void setLastUrgeTime(Date lastUrgeTime) {
        this.lastUrgeTime = lastUrgeTime;
    }
}
