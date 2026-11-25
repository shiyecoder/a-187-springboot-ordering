package com.ordering.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 系统角色实体类
 * 对应数据库表：sys_role
 * 用于存储系统角色信息，实现基于角色的权限控制（RBAC）
 */
public class SysRole implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 角色ID，主键，自增 */
    private Long id;

    /** 角色名称，如：管理员、商家、用户 */
    private String roleName;

    /** 角色标识键，如：admin、merchant、user，用于权限判断 */
    private String roleKey;

    /** 角色状态：0-禁用，1-正常 */
    private Integer status;

    /** 备注说明 */
    private String remark;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 角色关联的菜单ID列表（非数据库字段，用于角色授权操作） */
    private List<Long> menuIds;

    /**
     * 无参构造方法
     */
    public SysRole() {
    }

    /**
     * 获取角色ID
     *
     * @return 角色ID
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置角色ID
     *
     * @param id 角色ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取角色名称
     *
     * @return 角色名称
     */
    public String getRoleName() {
        return roleName;
    }

    /**
     * 设置角色名称
     *
     * @param roleName 角色名称
     */
    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    /**
     * 获取角色标识键
     *
     * @return 角色标识键
     */
    public String getRoleKey() {
        return roleKey;
    }

    /**
     * 设置角色标识键
     *
     * @param roleKey 角色标识键
     */
    public void setRoleKey(String roleKey) {
        this.roleKey = roleKey;
    }

    /**
     * 获取角色状态
     *
     * @return 状态：0-禁用，1-正常
     */
    public Integer getStatus() {
        return status;
    }

    /**
     * 设置角色状态
     *
     * @param status 状态：0-禁用，1-正常
     */
    public void setStatus(Integer status) {
        this.status = status;
    }

    /**
     * 获取备注说明
     *
     * @return 备注说明
     */
    public String getRemark() {
        return remark;
    }

    /**
     * 设置备注说明
     *
     * @param remark 备注说明
     */
    public void setRemark(String remark) {
        this.remark = remark;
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
     * 获取角色关联的菜单ID列表（非数据库字段）
     *
     * @return 菜单ID列表
     */
    public List<Long> getMenuIds() {
        return menuIds;
    }

    /**
     * 设置角色关联的菜单ID列表（非数据库字段）
     *
     * @param menuIds 菜单ID列表
     */
    public void setMenuIds(List<Long> menuIds) {
        this.menuIds = menuIds;
    }
}
