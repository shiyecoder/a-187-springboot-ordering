package com.ordering.service;

import com.ordering.entity.SysMenu;

import java.util.List;

/**
 * 系统菜单服务接口
 * 提供菜单管理的业务逻辑操作，包括菜单的增删改查及树形结构构建功能
 */
public interface SysMenuService {

    /**
     * 查询所有菜单列表（不构建树形结构）
     *
     * @return 所有菜单列表
     */
    List<SysMenu> findAll();

    /**
     * 查询菜单树形结构
     * 将所有菜单组装为树形结构，顶级菜单的parentId为0
     *
     * @return 树形结构的菜单列表（仅包含顶级菜单，子菜单通过children属性嵌套）
     */
    List<SysMenu> findMenuTree();

    /**
     * 根据角色ID查询菜单树形结构
     * 仅返回指定角色拥有权限的菜单，并构建树形结构
     *
     * @param roleId 角色ID
     * @return 该角色可访问的树形菜单列表
     */
    List<SysMenu> findMenuTreeByRoleId(Long roleId);

    /**
     * 根据ID查询菜单信息
     *
     * @param id 菜单ID
     * @return 菜单信息，不存在则返回null
     */
    SysMenu findById(Long id);

    /**
     * 新增菜单
     *
     * @param menu 菜单信息
     */
    void save(SysMenu menu);

    /**
     * 更新菜单信息
     *
     * @param menu 菜单信息（需包含菜单ID）
     */
    void update(SysMenu menu);

    /**
     * 根据ID删除菜单
     *
     * @param id 菜单ID
     */
    void deleteById(Long id);
}
