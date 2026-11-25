package com.ordering.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 菜品分类实体类
 * 对应数据库表：dish_category
 * 用于存储商家的菜品分类信息，如：热菜、凉菜、饮品等
 */
public class DishCategory implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 分类ID，主键，自增 */
    private Long id;

    /** 所属商家ID，对应merchant表的id */
    private Long merchantId;

    /** 分类名称，如：热菜、凉菜、主食、饮品 */
    private String categoryName;

    /** 排序序号，值越小越靠前 */
    private Integer sortOrder;

    /** 分类状态：0-禁用，1-启用 */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 所属商家名称（非数据库字段，用于前端展示） */
    private String merchantName;

    /**
     * 无参构造方法
     */
    public DishCategory() {
    }

    /**
     * 获取分类ID
     *
     * @return 分类ID
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置分类ID
     *
     * @param id 分类ID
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
     * 获取分类名称
     *
     * @return 分类名称
     */
    public String getCategoryName() {
        return categoryName;
    }

    /**
     * 设置分类名称
     *
     * @param categoryName 分类名称
     */
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    /**
     * 获取排序序号
     *
     * @return 排序序号
     */
    public Integer getSortOrder() {
        return sortOrder;
    }

    /**
     * 设置排序序号
     *
     * @param sortOrder 排序序号
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 获取分类状态
     *
     * @return 状态：0-禁用，1-启用
     */
    public Integer getStatus() {
        return status;
    }

    /**
     * 设置分类状态
     *
     * @param status 状态：0-禁用，1-启用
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
}
