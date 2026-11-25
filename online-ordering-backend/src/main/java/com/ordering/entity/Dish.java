package com.ordering.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 菜品实体类
 * 对应数据库表：dish
 * 用于存储商家发布的菜品详细信息
 */
public class Dish implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 菜品ID，主键，自增 */
    private Long id;

    /** 所属商家ID，对应merchant表的id */
    private Long merchantId;

    /** 所属分类ID，对应dish_category表的id */
    private Long categoryId;

    /** 菜品名称 */
    private String dishName;

    /** 菜品图片URL */
    private String image;

    /** 当前售价（元） */
    private Double price;

    /** 原价（元），用于显示折扣信息 */
    private Double originalPrice;

    /** 菜品描述/简介 */
    private String description;

    /** 累计销量 */
    private Integer sales;

    /** 菜品状态：0-下架，1-上架 */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 所属商家名称（非数据库字段，用于前端展示） */
    private String merchantName;

    /** 所属分类名称（非数据库字段，用于前端展示） */
    private String categoryName;

    /**
     * 无参构造方法
     */
    public Dish() {
    }

    /**
     * 获取菜品ID
     *
     * @return 菜品ID
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置菜品ID
     *
     * @param id 菜品ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取所属商家ID
     *
     * @return 商家ID
     */
    public Long getMerchantId() {
        return merchantId;
    }

    /**
     * 设置所属商家ID
     *
     * @param merchantId 商家ID
     */
    public void setMerchantId(Long merchantId) {
        this.merchantId = merchantId;
    }

    /**
     * 获取所属分类ID
     *
     * @return 分类ID
     */
    public Long getCategoryId() {
        return categoryId;
    }

    /**
     * 设置所属分类ID
     *
     * @param categoryId 分类ID
     */
    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    /**
     * 获取菜品名称
     *
     * @return 菜品名称
     */
    public String getDishName() {
        return dishName;
    }

    /**
     * 设置菜品名称
     *
     * @param dishName 菜品名称
     */
    public void setDishName(String dishName) {
        this.dishName = dishName;
    }

    /**
     * 获取菜品图片URL
     *
     * @return 图片URL
     */
    public String getImage() {
        return image;
    }

    /**
     * 设置菜品图片URL
     *
     * @param image 图片URL
     */
    public void setImage(String image) {
        this.image = image;
    }

    /**
     * 获取当前售价
     *
     * @return 当前售价（元）
     */
    public Double getPrice() {
        return price;
    }

    /**
     * 设置当前售价
     *
     * @param price 当前售价（元）
     */
    public void setPrice(Double price) {
        this.price = price;
    }

    /**
     * 获取原价
     *
     * @return 原价（元）
     */
    public Double getOriginalPrice() {
        return originalPrice;
    }

    /**
     * 设置原价
     *
     * @param originalPrice 原价（元）
     */
    public void setOriginalPrice(Double originalPrice) {
        this.originalPrice = originalPrice;
    }

    /**
     * 获取菜品描述
     *
     * @return 菜品描述
     */
    public String getDescription() {
        return description;
    }

    /**
     * 设置菜品描述
     *
     * @param description 菜品描述
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * 获取累计销量
     *
     * @return 累计销量
     */
    public Integer getSales() {
        return sales;
    }

    /**
     * 设置累计销量
     *
     * @param sales 累计销量
     */
    public void setSales(Integer sales) {
        this.sales = sales;
    }

    /**
     * 获取菜品状态
     *
     * @return 状态：0-下架，1-上架
     */
    public Integer getStatus() {
        return status;
    }

    /**
     * 设置菜品状态
     *
     * @param status 状态：0-下架，1-上架
     */
    public void setStatus(Integer status) {
        this.status = status;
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
     * 获取所属商家名称（非数据库字段）
     *
     * @return 商家名称
     */
    public String getMerchantName() {
        return merchantName;
    }

    /**
     * 设置所属商家名称（非数据库字段）
     *
     * @param merchantName 商家名称
     */
    public void setMerchantName(String merchantName) {
        this.merchantName = merchantName;
    }

    /**
     * 获取所属分类名称（非数据库字段）
     *
     * @return 分类名称
     */
    public String getCategoryName() {
        return categoryName;
    }

    /**
     * 设置所属分类名称（非数据库字段）
     *
     * @param categoryName 分类名称
     */
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
}
