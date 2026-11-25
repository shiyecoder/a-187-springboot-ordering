package com.ordering.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 系统菜单实体类
 * 对应数据库表：sys_menu
 * 用于存储系统菜单和权限信息，支持树形结构的菜单层级
 */
public class SysMenu implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 菜单ID，主键，自增 */
    private Long id;

    /** 菜单名称，显示在导航栏中的文字 */
    private String menuName;

    /** 父菜单ID，顶级菜单为0 */
    private Long parentId;

    /** 显示排序号，值越小越靠前 */
    private Integer orderNum;

    /** 路由地址，前端路由路径 */
    private String path;

    /** 组件路径，前端组件的文件路径 */
    private String component;

    /** 菜单类型：M-目录，C-菜单，F-按钮 */
    private String menuType;

    /** 是否可见：0-隐藏，1-显示 */
    private Integer visible;

    /** 菜单图标名称 */
    private String icon;

    /** 菜单状态：0-禁用，1-正常 */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 子菜单列表（非数据库字段，用于构建菜单树形结构） */
    private List<SysMenu> children;

    /**
     * 无参构造方法
     */
    public SysMenu() {
    }

    /**
     * 获取菜单ID
     *
     * @return 菜单ID
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置菜单ID
     *
     * @param id 菜单ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取菜单名称
     *
     * @return 菜单名称
     */
    public String getMenuName() {
        return menuName;
    }

    /**
     * 设置菜单名称
     *
     * @param menuName 菜单名称
     */
    public void setMenuName(String menuName) {
        this.menuName = menuName;
    }

    /**
     * 获取父菜单ID
     *
     * @return 父菜单ID，顶级菜单为0
     */
    public Long getParentId() {
        return parentId;
    }

    /**
     * 设置父菜单ID
     *
     * @param parentId 父菜单ID，顶级菜单为0
     */
    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    /**
     * 获取显示排序号
     *
     * @return 排序号
     */
    public Integer getOrderNum() {
        return orderNum;
    }

    /**
     * 设置显示排序号
     *
     * @param orderNum 排序号
     */
    public void setOrderNum(Integer orderNum) {
        this.orderNum = orderNum;
    }

    /**
     * 获取路由地址
     *
     * @return 前端路由路径
     */
    public String getPath() {
        return path;
    }

    /**
     * 设置路由地址
     *
     * @param path 前端路由路径
     */
    public void setPath(String path) {
        this.path = path;
    }

    /**
     * 获取组件路径
     *
     * @return 前端组件文件路径
     */
    public String getComponent() {
        return component;
    }

    /**
     * 设置组件路径
     *
     * @param component 前端组件文件路径
     */
    public void setComponent(String component) {
        this.component = component;
    }

    /**
     * 获取菜单类型
     *
     * @return 菜单类型：M-目录，C-菜单，F-按钮
     */
    public String getMenuType() {
        return menuType;
    }

    /**
     * 设置菜单类型
     *
     * @param menuType 菜单类型：M-目录，C-菜单，F-按钮
     */
    public void setMenuType(String menuType) {
        this.menuType = menuType;
    }

    /**
     * 获取是否可见
     *
     * @return 是否可见：0-隐藏，1-显示
     */
    public Integer getVisible() {
        return visible;
    }

    /**
     * 设置是否可见
     *
     * @param visible 是否可见：0-隐藏，1-显示
     */
    public void setVisible(Integer visible) {
        this.visible = visible;
    }

    /**
     * 获取菜单图标
     *
     * @return 图标名称
     */
    public String getIcon() {
        return icon;
    }

    /**
     * 设置菜单图标
     *
     * @param icon 图标名称
     */
    public void setIcon(String icon) {
        this.icon = icon;
    }

    /**
     * 获取菜单状态
     *
     * @return 状态：0-禁用，1-正常
     */
    public Integer getStatus() {
        return status;
    }

    /**
     * 设置菜单状态
     *
     * @param status 状态：0-禁用，1-正常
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
     * 获取子菜单列表（非数据库字段）
     *
     * @return 子菜单列表
     */
    public List<SysMenu> getChildren() {
        return children;
    }

    /**
     * 设置子菜单列表（非数据库字段）
     *
     * @param children 子菜单列表
     */
    public void setChildren(List<SysMenu> children) {
        this.children = children;
    }
}
