package com.ordering.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 系统用户实体类
 * 对应数据库表：sys_user
 * 用于存储系统中所有用户的基本信息，包括管理员、商家和普通用户
 */
public class SysUser implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID，主键，自增 */
    private Long id;

    /** 用户名，用于登录，唯一 */
    private String username;

    /** 密码，存储加密后的密码 */
    private String password;

    /** 昵称，用户的显示名称 */
    private String nickname;

    /** 手机号码 */
    private String phone;

    /** 邮箱地址 */
    private String email;

    /** 头像URL地址 */
    private String avatar;

    /** 性别：0-未知，1-男，2-女 */
    private Integer gender;

    /** 账号状态：0-禁用，1-正常 */
    private Integer status;

    /** 用户类型：1-普通用户，2-商家，3-管理员（与 sys_user.user_type 含义一致） */
    private Integer userType;

    /** 账户余额（元） */
    private java.math.BigDecimal balance;

    /** 支付密码（MD5加密存储） */
    private String payPassword;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 角色名称（非数据库字段，用于前端展示） */
    private String roleName;

    /** 角色ID（非数据库字段，用于用户角色关联操作） */
    private Long roleId;

    /**
     * 无参构造方法
     */
    public SysUser() {
    }

    /**
     * 获取用户ID
     *
     * @return 用户ID
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置用户ID
     *
     * @param id 用户ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取用户名
     *
     * @return 用户名
     */
    public String getUsername() {
        return username;
    }

    /**
     * 设置用户名
     *
     * @param username 用户名
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * 获取密码
     *
     * @return 加密后的密码
     */
    public String getPassword() {
        return password;
    }

    /**
     * 设置密码
     *
     * @param password 加密后的密码
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * 获取昵称
     *
     * @return 昵称
     */
    public String getNickname() {
        return nickname;
    }

    /**
     * 设置昵称
     *
     * @param nickname 昵称
     */
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    /**
     * 获取手机号码
     *
     * @return 手机号码
     */
    public String getPhone() {
        return phone;
    }

    /**
     * 设置手机号码
     *
     * @param phone 手机号码
     */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    /**
     * 获取邮箱地址
     *
     * @return 邮箱地址
     */
    public String getEmail() {
        return email;
    }

    /**
     * 设置邮箱地址
     *
     * @param email 邮箱地址
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * 获取头像URL
     *
     * @return 头像URL地址
     */
    public String getAvatar() {
        return avatar;
    }

    /**
     * 设置头像URL
     *
     * @param avatar 头像URL地址
     */
    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    /**
     * 获取性别
     *
     * @return 性别：0-未知，1-男，2-女
     */
    public Integer getGender() {
        return gender;
    }

    /**
     * 设置性别
     *
     * @param gender 性别：0-未知，1-男，2-女
     */
    public void setGender(Integer gender) {
        this.gender = gender;
    }

    /**
     * 获取账号状态
     *
     * @return 状态：0-禁用，1-正常
     */
    public Integer getStatus() {
        return status;
    }

    /**
     * 设置账号状态
     *
     * @param status 状态：0-禁用，1-正常
     */
    public void setStatus(Integer status) {
        this.status = status;
    }

    /**
     * 获取用户类型
     *
     * @return 用户类型：1-普通用户，2-商家，3-管理员
     */
    public Integer getUserType() {
        return userType;
    }

    /**
     * 设置用户类型
     *
     * @param userType 用户类型：1-普通用户，2-商家，3-管理员
     */
    public void setUserType(Integer userType) {
        this.userType = userType;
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
     * 获取角色名称（非数据库字段）
     *
     * @return 角色名称
     */
    public String getRoleName() {
        return roleName;
    }

    /**
     * 设置角色名称（非数据库字段）
     *
     * @param roleName 角色名称
     */
    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    /**
     * 获取角色ID（非数据库字段）
     *
     * @return 角色ID
     */
    public Long getRoleId() {
        return roleId;
    }

    /**
     * 设置角色ID（非数据库字段）
     *
     * @param roleId 角色ID
     */
    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    /**
     * 获取账户余额
     */
    public java.math.BigDecimal getBalance() {
        return balance;
    }

    /**
     * 设置账户余额
     */
    public void setBalance(java.math.BigDecimal balance) {
        this.balance = balance;
    }

    /**
     * 获取支付密码
     */
    public String getPayPassword() {
        return payPassword;
    }

    /**
     * 设置支付密码
     */
    public void setPayPassword(String payPassword) {
        this.payPassword = payPassword;
    }
}
