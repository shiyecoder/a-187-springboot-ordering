package com.ordering.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 购物车实体类
 * 对应数据库表：cart
 * 用于存储用户添加到购物车中的菜品信息
 */
public class Cart implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 购物车记录ID，主键，自增 */
    private Long id;

    /** 用户ID，对应sys_user表的id */
    private Long userId;

    /** 商家ID，对应merchant表的id */
    private Long merchantId;

    /** 菜品ID，对应dish表的id */
    private Long dishId;

    /** 菜品数量 */
    private Integer quantity;

    /** 创建时间（加入购物车时间） */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 菜品名称（非数据库字段，来源于dish表，用于展示） */
    private String dishName;

    /** 菜品图片URL（非数据库字段，来源于dish表，用于展示） */
    private String dishImage;

    /** 菜品单价（非数据库字段，来源于dish表，用于计算金额） */
    private Double dishPrice;

    /** 商家名称（非数据库字段，来源于merchant表，用于展示） */
    private String merchantName;

    /**
     * 无参构造方法
     */
    public Cart() {
    }

    /**
     * 获取购物车记录ID
     *
     * @return 购物车记录ID
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置购物车记录ID
     *
     * @param id 购物车记录ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取用户ID
     *
     * @return 用户ID
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置用户ID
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
     * 获取菜品数量
     *
     * @return 菜品数量
     */
    public Integer getQuantity() {
        return quantity;
    }

    /**
     * 设置菜品数量
     *
     * @param quantity 菜品数量
     */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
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
     * 获取菜品名称（非数据库字段）
     *
     * @return 菜品名称
     */
    public String getDishName() {
        return dishName;
    }

    /**
     * 设置菜品名称（非数据库字段）
     *
     * @param dishName 菜品名称
     */
    public void setDishName(String dishName) {
        this.dishName = dishName;
    }

    /**
     * 获取菜品图片URL（非数据库字段）
     *
     * @return 菜品图片URL
     */
    public String getDishImage() {
        return dishImage;
    }

    /**
     * 设置菜品图片URL（非数据库字段）
     *
     * @param dishImage 菜品图片URL
     */
    public void setDishImage(String dishImage) {
        this.dishImage = dishImage;
    }

    /**
     * 获取菜品单价（非数据库字段）
     *
     * @return 菜品单价（元）
     */
    public Double getDishPrice() {
        return dishPrice;
    }

    /**
     * 设置菜品单价（非数据库字段）
     *
     * @param dishPrice 菜品单价（元）
     */
    public void setDishPrice(Double dishPrice) {
        this.dishPrice = dishPrice;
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
}
