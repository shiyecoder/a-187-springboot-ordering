package com.ordering.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 收货地址实体类
 * 对应数据库表：address
 * 用于存储用户的收货地址信息，支持设置默认地址
 */
public class Address implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 地址ID，主键，自增 */
    private Long id;

    /** 用户ID，对应sys_user表的id */
    private Long userId;

    /** 联系人姓名 */
    private String contactName;

    /** 联系人电话 */
    private String contactPhone;

    /** 地址（省市区等主要地址信息） */
    private String address;

    /** 详细地址（楼栋、门牌号等） */
    private String detailAddress;

    /** 是否为默认地址：0-否，1-是 */
    private Integer isDefault;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /**
     * 无参构造方法
     */
    public Address() {
    }

    /**
     * 获取地址ID
     *
     * @return 地址ID
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置地址ID
     *
     * @param id 地址ID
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
     * 获取联系人姓名
     *
     * @return 联系人姓名
     */
    public String getContactName() {
        return contactName;
    }

    /**
     * 设置联系人姓名
     *
     * @param contactName 联系人姓名
     */
    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    /**
     * 获取联系人电话
     *
     * @return 联系人电话
     */
    public String getContactPhone() {
        return contactPhone;
    }

    /**
     * 设置联系人电话
     *
     * @param contactPhone 联系人电话
     */
    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    /**
     * 获取地址
     *
     * @return 省市区等主要地址信息
     */
    public String getAddress() {
        return address;
    }

    /**
     * 设置地址
     *
     * @param address 省市区等主要地址信息
     */
    public void setAddress(String address) {
        this.address = address;
    }

    /**
     * 获取详细地址
     *
     * @return 楼栋、门牌号等详细地址
     */
    public String getDetailAddress() {
        return detailAddress;
    }

    /**
     * 设置详细地址
     *
     * @param detailAddress 楼栋、门牌号等详细地址
     */
    public void setDetailAddress(String detailAddress) {
        this.detailAddress = detailAddress;
    }

    /**
     * 获取是否为默认地址
     *
     * @return 是否默认：0-否，1-是
     */
    public Integer getIsDefault() {
        return isDefault;
    }

    /**
     * 设置是否为默认地址
     *
     * @param isDefault 是否默认：0-否，1-是
     */
    public void setIsDefault(Integer isDefault) {
        this.isDefault = isDefault;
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
}
