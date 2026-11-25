package com.ordering.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 评价实体类
 * 对应数据库表：review
 * 用于存储用户对已完成订单的评价信息，支持商家回复
 */
public class Review implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 评价ID，主键，自增 */
    private Long id;

    /** 关联的订单ID，对应orders表的id */
    private Long orderId;

    /** 评价用户ID，对应sys_user表的id */
    private Long userId;

    /** 被评价的商家ID，对应merchant表的id */
    private Long merchantId;

    /** 评分，1-5分 */
    private Integer rating;

    /** 评价内容 */
    private String content;

    /** 评价图片URL，多张图片用逗号分隔 */
    private String images;

    /** 商家回复内容 */
    private String reply;

    /** 商家回复时间 */
    private Date replyTime;

    /** 评价状态：0-隐藏，1-显示 */
    private Integer status;

    /** 创建时间（评价时间） */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 评价用户的用户名（非数据库字段，来源于sys_user表，用于展示） */
    private String username;

    /** 被评价商家的名称（非数据库字段，来源于merchant表，用于展示） */
    private String merchantName;

    /** 评价用户的头像URL（非数据库字段，来源于sys_user表，用于展示） */
    private String userAvatar;

    /**
     * 无参构造方法
     */
    public Review() {
    }

    /**
     * 获取评价ID
     *
     * @return 评价ID
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置评价ID
     *
     * @param id 评价ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取关联的订单ID
     *
     * @return 订单ID
     */
    public Long getOrderId() {
        return orderId;
    }

    /**
     * 设置关联的订单ID
     *
     * @param orderId 订单ID
     */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    /**
     * 获取评价用户ID
     *
     * @return 用户ID
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置评价用户ID
     *
     * @param userId 用户ID
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 获取被评价的商家ID
     *
     * @return 商家ID
     */
    public Long getMerchantId() {
        return merchantId;
    }

    /**
     * 设置被评价的商家ID
     *
     * @param merchantId 商家ID
     */
    public void setMerchantId(Long merchantId) {
        this.merchantId = merchantId;
    }

    /**
     * 获取评分
     *
     * @return 评分（1-5分）
     */
    public Integer getRating() {
        return rating;
    }

    /**
     * 设置评分
     *
     * @param rating 评分（1-5分）
     */
    public void setRating(Integer rating) {
        this.rating = rating;
    }

    /**
     * 获取评价内容
     *
     * @return 评价内容
     */
    public String getContent() {
        return content;
    }

    /**
     * 设置评价内容
     *
     * @param content 评价内容
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * 获取评价图片URL
     *
     * @return 图片URL，多张用逗号分隔
     */
    public String getImages() {
        return images;
    }

    /**
     * 设置评价图片URL
     *
     * @param images 图片URL，多张用逗号分隔
     */
    public void setImages(String images) {
        this.images = images;
    }

    /**
     * 获取商家回复内容
     *
     * @return 回复内容
     */
    public String getReply() {
        return reply;
    }

    /**
     * 设置商家回复内容
     *
     * @param reply 回复内容
     */
    public void setReply(String reply) {
        this.reply = reply;
    }

    /**
     * 获取商家回复时间
     *
     * @return 回复时间
     */
    public Date getReplyTime() {
        return replyTime;
    }

    /**
     * 设置商家回复时间
     *
     * @param replyTime 回复时间
     */
    public void setReplyTime(Date replyTime) {
        this.replyTime = replyTime;
    }

    /**
     * 获取评价状态
     *
     * @return 状态：0-隐藏，1-显示
     */
    public Integer getStatus() {
        return status;
    }

    /**
     * 设置评价状态
     *
     * @param status 状态：0-隐藏，1-显示
     */
    public void setStatus(Integer status) {
        this.status = status;
    }

    /**
     * 获取创建时间
     *
     * @return 创建时间（评价时间）
     */
    public Date getCreateTime() {
        return createTime;
    }

    /**
     * 设置创建时间
     *
     * @param createTime 创建时间（评价时间）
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
     * 获取评价用户的用户名（非数据库字段）
     *
     * @return 用户名
     */
    public String getUsername() {
        return username;
    }

    /**
     * 设置评价用户的用户名（非数据库字段）
     *
     * @param username 用户名
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * 获取被评价商家的名称（非数据库字段）
     *
     * @return 商家名称
     */
    public String getMerchantName() {
        return merchantName;
    }

    /**
     * 设置被评价商家的名称（非数据库字段）
     *
     * @param merchantName 商家名称
     */
    public void setMerchantName(String merchantName) {
        this.merchantName = merchantName;
    }

    /**
     * 获取评价用户的头像URL（非数据库字段）
     *
     * @return 用户头像URL
     */
    public String getUserAvatar() {
        return userAvatar;
    }

    /**
     * 设置评价用户的头像URL（非数据库字段）
     *
     * @param userAvatar 用户头像URL
     */
    public void setUserAvatar(String userAvatar) {
        this.userAvatar = userAvatar;
    }
}
