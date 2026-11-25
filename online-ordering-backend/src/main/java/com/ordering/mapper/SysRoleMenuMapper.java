package com.ordering.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色菜单关联Mapper接口
 * 负责角色菜单关联表（sys_role_menu）的数据库操作
 * 用于维护角色与菜单的多对多关系，实现权限分配功能
 */
@Mapper
public interface SysRoleMenuMapper {

    /**
     * 批量新增角色菜单关联记录
     * 为指定角色分配多个菜单权限
     *
     * @param roleId  角色ID
     * @param menuIds 菜单ID列表
     * @return 影响行数
     */
    int insertBatch(@Param("roleId") Long roleId, @Param("menuIds") List<Long> menuIds);

    /**
     * 根据角色ID删除所有菜单关联
     * 通常在重新分配权限前调用
     *
     * @param roleId 角色ID
     * @return 影响行数
     */
    int deleteByRoleId(Long roleId);

    /**
     * 根据角色ID查询其关联的所有菜单ID
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    List<Long> findMenuIdsByRoleId(Long roleId);
}
