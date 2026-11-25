package com.ordering.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 商家实体类
 * 对应数据库表：merchant
 * 用于存储商家（店铺）的详细信息，与系统用户表通过userId关联
 */
public class Merchant implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 商家ID，主键，自增 */
    private Long id;

    /** 关联的用户ID，对应sys_user表的id */
    private Long userId;

    /** 店铺名称 */
    private String storeName;

    /** 店铺Logo图片URL */
    private String storeLogo;

    /** 店铺展示图片URL */
    private String storeImage;

    /** 店铺描述/简介 */
    private String description;

    /** 店铺地址 */
    private String address;

    /** 联系电话 */
    private String phone;

    /** 营业时间，如：09:00-22:00 */
    private String businessHours;

    /** 店铺状态：0-休息中，1-营业中，2-审核中，3-已关闭 */
    private Integer status;

    /** 店铺评分，满分5分 */
    private Double rating;

    /** 月销量 */
    private Integer monthlySales;

    /** 起送价格（元） */
    private Double minPrice;

    /** 配送费（元） */
    private Double deliveryFee;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 关联用户的用户名（非数据库字段，来源于sys_user表，用于展示） */
    private String username;

    /**
     * 无参构造方法
     */
    public Merchant() {
    }

    /**
     * 获取商家ID
     *
     * @return 商家ID
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置商家ID
     *
     * @param id 商家ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取关联的用户ID
     *
     * @return 用户ID
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置关联的用户ID
     *
     * @param userId 用户ID
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 获取店铺名称
     *
     * @return 店铺名称
     */
    public String getStoreName() {
        return storeName;
    }

    /**
     * 设置店铺名称
     *
     * @param storeName 店铺名称
     */
    public void setStoreName(String storeName) {
        this.storeName = storeName;
    }

    /**
     * 获取店铺Logo图片URL
     *
     * @return Logo图片URL
     */
    public String getStoreLogo() {
        return storeLogo;
    }

    /**
     * 设置店铺Logo图片URL
     *
     * @param storeLogo Logo图片URL
     */
    public void setStoreLogo(String storeLogo) {
        this.storeLogo = storeLogo;
    }

    /**
     * 获取店铺展示图片URL
     *
     * @return 展示图片URL
     */
    public String getStoreImage() {
        return storeImage;
    }

    /**
     * 设置店铺展示图片URL
     *
     * @param storeImage 展示图片URL
     */
    public void setStoreImage(String storeImage) {
        this.storeImage = storeImage;
    }

    /**
     * 获取店铺描述
     *
     * @return 店铺描述
     */
    public String getDescription() {
        return description;
    }

    /**
     * 设置店铺描述
     *
     * @param description 店铺描述
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * 获取店铺地址
     *
     * @return 店铺地址
     */
    public String getAddress() {
        return address;
    }

    /**
     * 设置店铺地址
     *
     * @param address 店铺地址
     */
    public void setAddress(String address) {
        this.address = address;
    }

    /**
     * 获取联系电话
     *
     * @return 联系电话
     */
    public String getPhone() {
        return phone;
    }

    /**
     * 设置联系电话
     *
     * @param phone 联系电话
     */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    /**
     * 获取营业时间
     *
     * @return 营业时间字符串
     */
    public String getBusinessHours() {
        return businessHours;
    }

    /**
     * 设置营业时间
     *
     * @param businessHours 营业时间字符串
     */
    public void setBusinessHours(String businessHours) {
        this.businessHours = businessHours;
    }

    /**
     * 获取店铺状态
     *
     * @return 状态：0-休息中，1-营业中，2-审核中，3-已关闭
     */
    public Integer getStatus() {
        return status;
    }

    /**
     * 设置店铺状态
     *
     * @param status 状态：0-休息中，1-营业中，2-审核中，3-已关闭
     */
    public void setStatus(Integer status) {
        this.status = status;
    }

    /**
     * 获取店铺评分
     *
     * @return 评分（满分5分）
     */
    public Double getRating() {
        return rating;
    }

    /**
     * 设置店铺评分
     *
     * @param rating 评分（满分5分）
     */
    public void setRating(Double rating) {
        this.rating = rating;
    }

    /**
     * 获取月销量
     *
     * @return 月销量
     */
    public Integer getMonthlySales() {
        return monthlySales;
    }

    /**
     * 设置月销量
     *
     * @param monthlySales 月销量
     */
    public void setMonthlySales(Integer monthlySales) {
        this.monthlySales = monthlySales;
    }

    /**
     * 获取起送价格
     *
     * @return 起送价格（元）
     */
    public Double getMinPrice() {
        return minPrice;
    }

    /**
     * 设置起送价格
     *
     * @param minPrice 起送价格（元）
     */
    public void setMinPrice(Double minPrice) {
        this.minPrice = minPrice;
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
     * 获取关联用户的用户名（非数据库字段）
     *
     * @return 用户名
     */
    public String getUsername() {
        return username;
    }

    /**
     * 设置关联用户的用户名（非数据库字段）
     *
     * @param username 用户名
     */
    public void setUsername(String username) {
        this.username = username;
    }
}
