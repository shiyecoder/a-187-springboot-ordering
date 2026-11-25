package com.ordering.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 收藏实体类
 * 对应数据库表：favorite
 * 用于存储用户收藏的商家信息，方便用户快速访问常用商家
 */
public class Favorite implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 收藏记录ID，主键，自增 */
    private Long id;

    /** 用户ID，对应sys_user表的id */
    private Long userId;

    /** 商家ID，对应merchant表的id */
    private Long merchantId;

    /** 创建时间（收藏时间） */
    private Date createTime;

    /** 商家名称（非数据库字段，来源于merchant表，用于展示） */
    private String merchantName;

    /** 商家Logo图片URL（非数据库字段，来源于merchant表，用于展示） */
    private String storeLogo;

    /** 商家评分（非数据库字段，来源于merchant表，用于展示） */
    private Double rating;

    /**
     * 无参构造方法
     */
    public Favorite() {
    }

    /**
     * 获取收藏记录ID
     *
     * @return 收藏记录ID
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置收藏记录ID
     *
     * @param id 收藏记录ID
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
     * 获取创建时间
     *
     * @return 创建时间（收藏时间）
     */
    public Date getCreateTime() {
        return createTime;
    }

    /**
     * 设置创建时间
     *
     * @param createTime 创建时间（收藏时间）
     */
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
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
     * 获取商家Logo图片URL（非数据库字段）
     *
     * @return Logo图片URL
     */
    public String getStoreLogo() {
        return storeLogo;
    }

    /**
     * 设置商家Logo图片URL（非数据库字段）
     *
     * @param storeLogo Logo图片URL
     */
    public void setStoreLogo(String storeLogo) {
        this.storeLogo = storeLogo;
    }

    /**
     * 获取商家评分（非数据库字段）
     *
     * @return 商家评分
     */
    public Double getRating() {
        return rating;
    }

    /**
     * 设置商家评分（非数据库字段）
     *
     * @param rating 商家评分
     */
    public void setRating(Double rating) {
        this.rating = rating;
    }
}
