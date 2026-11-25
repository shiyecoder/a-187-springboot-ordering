package com.ordering.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 投诉实体类
 * 对应数据库表：complaint
 * 用于存储用户对商家或订单的投诉信息，支持管理员回复处理
 */
public class Complaint implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 投诉ID，主键，自增 */
    private Long id;

    /** 投诉用户ID，对应sys_user表的id */
    private Long userId;

    /** 被投诉的商家ID，对应merchant表的id */
    private Long merchantId;

    /** 关联的订单ID，对应orders表的id */
    private Long orderId;

    /** 投诉类型：1-食品质量，2-配送问题，3-服务态度，4-其他 */
    private Integer type;

    /** 投诉内容描述 */
    private String content;

    /** 投诉图片URL，多张图片用逗号分隔 */
    private String images;

    /** 投诉处理状态：0-待处理，1-处理中，2-已处理，3-已驳回 */
    private Integer status;

    /** 回复/处理结果内容 */
    private String reply;

    /** 回复/处理时间 */
    private Date replyTime;

    /** 创建时间（投诉时间） */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 投诉用户的用户名（非数据库字段，来源于sys_user表，用于展示） */
    private String username;

    /** 被投诉商家的名称（非数据库字段，来源于merchant表，用于展示） */
    private String merchantName;

    /** 关联的订单编号（非数据库字段，来源于orders表，用于展示） */
    private String orderNo;

    /**
     * 无参构造方法
     */
    public Complaint() {
    }

    /**
     * 获取投诉ID
     *
     * @return 投诉ID
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置投诉ID
     *
     * @param id 投诉ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取投诉用户ID
     *
     * @return 用户ID
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置投诉用户ID
     *
     * @param userId 用户ID
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 获取被投诉的商家ID
     *
     * @return 商家ID
     */
    public Long getMerchantId() {
        return merchantId;
    }

    /**
     * 设置被投诉的商家ID
     *
     * @param merchantId 商家ID
     */
    public void setMerchantId(Long merchantId) {
        this.merchantId = merchantId;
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
     * 获取投诉类型
     *
     * @return 类型：1-食品质量，2-配送问题，3-服务态度，4-其他
     */
    public Integer getType() {
        return type;
    }

    /**
     * 设置投诉类型
     *
     * @param type 类型：1-食品质量，2-配送问题，3-服务态度，4-其他
     */
    public void setType(Integer type) {
        this.type = type;
    }

    /**
     * 获取投诉内容
     *
     * @return 投诉内容描述
     */
    public String getContent() {
        return content;
    }

    /**
     * 设置投诉内容
     *
     * @param content 投诉内容描述
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * 获取投诉图片URL
     *
     * @return 图片URL，多张用逗号分隔
     */
    public String getImages() {
        return images;
    }

    /**
     * 设置投诉图片URL
     *
     * @param images 图片URL，多张用逗号分隔
     */
    public void setImages(String images) {
        this.images = images;
    }

    /**
     * 获取投诉处理状态
     *
     * @return 状态：0-待处理，1-处理中，2-已处理，3-已驳回
     */
    public Integer getStatus() {
        return status;
    }

    /**
     * 设置投诉处理状态
     *
     * @param status 状态：0-待处理，1-处理中，2-已处理，3-已驳回
     */
    public void setStatus(Integer status) {
        this.status = status;
    }

    /**
     * 获取回复/处理结果内容
     *
     * @return 回复内容
     */
    public String getReply() {
        return reply;
    }

    /**
     * 设置回复/处理结果内容
     *
     * @param reply 回复内容
     */
    public void setReply(String reply) {
        this.reply = reply;
    }

    /**
     * 获取回复/处理时间
     *
     * @return 回复时间
     */
    public Date getReplyTime() {
        return replyTime;
    }

    /**
     * 设置回复/处理时间
     *
     * @param replyTime 回复时间
     */
    public void setReplyTime(Date replyTime) {
        this.replyTime = replyTime;
    }

    /**
     * 获取创建时间
     *
     * @return 创建时间（投诉时间）
     */
    public Date getCreateTime() {
        return createTime;
    }

    /**
     * 设置创建时间
     *
     * @param createTime 创建时间（投诉时间）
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
     * 获取投诉用户的用户名（非数据库字段）
     *
     * @return 用户名
     */
    public String getUsername() {
        return username;
    }

    /**
     * 设置投诉用户的用户名（非数据库字段）
     *
     * @param username 用户名
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * 获取被投诉商家的名称（非数据库字段）
     *
     * @return 商家名称
     */
    public String getMerchantName() {
        return merchantName;
    }

    /**
     * 设置被投诉商家的名称（非数据库字段）
     *
     * @param merchantName 商家名称
     */
    public void setMerchantName(String merchantName) {
        this.merchantName = merchantName;
    }

    /**
     * 获取关联的订单编号（非数据库字段）
     *
     * @return 订单编号
     */
    public String getOrderNo() {
        return orderNo;
    }

    /**
     * 设置关联的订单编号（非数据库字段）
     *
     * @param orderNo 订单编号
     */
    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }
}
