package com.ordering.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 订单明细实体类
 * 对应数据库表：order_item
 * 用于存储订单中每个菜品的详细信息，一个订单可包含多个订单明细
 */
public class OrderItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 明细ID，主键，自增 */
    private Long id;

    /** 所属订单ID，对应orders表的id */
    private Long orderId;

    /** 菜品ID，对应dish表的id */
    private Long dishId;

    /** 菜品名称（下单时快照，防止菜品信息变更影响历史订单） */
    private String dishName;

    /** 菜品图片URL（下单时快照） */
    private String dishImage;

    /** 菜品单价（下单时快照，元） */
    private Double price;

    /** 购买数量 */
    private Integer quantity;

    /** 小计金额（元），等于单价 × 数量 */
    private Double subtotal;

    /** 创建时间 */
    private Date createTime;

    /**
     * 无参构造方法
     */
    public OrderItem() {
    }

    /**
     * 获取明细ID
     *
     * @return 明细ID
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置明细ID
     *
     * @param id 明细ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取所属订单ID
     *
     * @return 订单ID
     */
    public Long getOrderId() {
        return orderId;
    }

    /**
     * 设置所属订单ID
     *
     * @param orderId 订单ID
     */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    /**
     * 获取菜品ID
     *
     * @return 菜品ID
     */
    public Long getDishId() {
        return dishId;
    }

    /**
     * 设置菜品ID
     *
     * @param dishId 菜品ID
     */
    public void setDishId(Long dishId) {
        this.dishId = dishId;
    }

    /**
     * 获取菜品名称
     *
     * @return 菜品名称（下单时快照）
     */
    public String getDishName() {
        return dishName;
    }

    /**
     * 设置菜品名称
     *
     * @param dishName 菜品名称（下单时快照）
     */
    public void setDishName(String dishName) {
        this.dishName = dishName;
    }

    /**
     * 获取菜品图片URL
     *
     * @return 菜品图片URL（下单时快照）
     */
    public String getDishImage() {
        return dishImage;
    }

    /**
     * 设置菜品图片URL
     *
     * @param dishImage 菜品图片URL（下单时快照）
     */
    public void setDishImage(String dishImage) {
        this.dishImage = dishImage;
    }

    /**
     * 获取菜品单价
     *
     * @return 菜品单价（元，下单时快照）
     */
    public Double getPrice() {
        return price;
    }

    /**
     * 设置菜品单价
     *
     * @param price 菜品单价（元，下单时快照）
     */
    public void setPrice(Double price) {
        this.price = price;
    }

    /**
     * 获取购买数量
     *
     * @return 购买数量
     */
    public Integer getQuantity() {
        return quantity;
    }

    /**
     * 设置购买数量
     *
     * @param quantity 购买数量
     */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    /**
     * 获取小计金额
     *
     * @return 小计金额（元）
     */
    public Double getSubtotal() {
        return subtotal;
    }

    /**
     * 设置小计金额
     *
     * @param subtotal 小计金额（元）
     */
    public void setSubtotal(Double subtotal) {
        this.subtotal = subtotal;
    }

    /**
     * 获取创建时间
     *
     * @return 创建时间
     */
    public Date getCreateTime() {
        return createTime;
    }

    /**
     * 设置创建时间
     *
     * @param createTime 创建时间
     */
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
