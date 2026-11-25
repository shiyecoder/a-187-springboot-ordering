package com.ordering.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 公告实体类
 * 对应数据库表：announcement
 * 用于存储系统发布的公告信息，支持不同类型和状态的公告管理
 */
public class Announcement implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 公告ID，主键，自增 */
    private Long id;

    /** 公告标题 */
    private String title;

    /** 公告内容，支持富文本 */
    private String content;

    /** 轮播图URL（首页轮播展示） */
    private String image;

    /** 公告类型：1-系统公告，2-活动通知，3-其他 */
    private Integer type;

    /** 公告状态：0-草稿/下架，1-已发布 */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /**
     * 无参构造方法
     */
    public Announcement() {
    }

    /**
     * 获取公告ID
     *
     * @return 公告ID
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置公告ID
     *
     * @param id 公告ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取公告标题
     *
     * @return 公告标题
     */
    public String getTitle() {
        return title;
    }

    /**
     * 设置公告标题
     *
     * @param title 公告标题
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * 获取公告内容
     *
     * @return 公告内容
     */
    public String getContent() {
        return content;
    }

    /**
     * 设置公告内容
     *
     * @param content 公告内容
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * 获取公告类型
     *
     * @return 类型：1-系统公告，2-活动通知，3-其他
     */
    public Integer getType() {
        return type;
    }

    /**
     * 设置公告类型
     *
     * @param type 类型：1-系统公告，2-活动通知，3-其他
     */
    public void setType(Integer type) {
        this.type = type;
    }

    /**
     * 获取公告状态
     *
     * @return 状态：0-草稿/下架，1-已发布
     */
    public Integer getStatus() {
        return status;
    }

    /**
     * 设置公告状态
     *
     * @param status 状态：0-草稿/下架，1-已发布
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

    /** 获取轮播图URL */
    public String getImage() {
        return image;
    }

    /** 设置轮播图URL */
    public void setImage(String image) {
        this.image = image;
    }
}
