package com.ordering.service;

import com.ordering.common.PageResult;
import com.ordering.entity.SysRole;

import java.util.List;

/**
 * 系统角色服务接口
 * 提供角色管理的业务逻辑操作，包括角色的增删改查及菜单权限分配功能
 */
public interface SysRoleService {

    /**
     * 根据ID查询角色信息
     *
     * @param id 角色ID
     * @return 角色信息，不存在则返回null
     */
    SysRole findById(Long id);

    /**
     * 分页条件查询角色列表
     *
     * @param pageNum  当前页码
     * @param pageSize 每页条数
     * @param roleName 角色名称（模糊查询，可为null）
     * @param status   角色状态（可为null）
     * @return 分页查询结果
     */
    PageResult<SysRole> findList(Integer pageNum, Integer pageSize, String roleName, Integer status);

    /**
     * 新增角色
     *
     * @param role 角色信息
     */
    void save(SysRole role);

    /**
     * 更新角色信息
     *
     * @param role 角色信息（需包含角色ID）
     */
    void update(SysRole role);

    /**
     * 根据ID删除角色
     *
     * @param id 角色ID
     */
    void deleteById(Long id);

    /**
     * 为角色分配菜单权限
     * 先删除该角色原有的所有菜单关联，再批量插入新的菜单关联
     *
     * @param roleId  角色ID
     * @param menuIds 菜单ID列表
     */
    void assignMenus(Long roleId, List<Long> menuIds);

    /**
     * 查询角色关联的所有菜单ID
     *
     * @param roleId 角色ID
     * @return 该角色关联的菜单ID列表
     */
    List<Long> getMenuIdsByRoleId(Long roleId);
}
