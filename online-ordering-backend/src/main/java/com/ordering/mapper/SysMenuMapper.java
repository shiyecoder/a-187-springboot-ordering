package com.ordering.mapper;

import com.ordering.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统菜单Mapper接口
 * 负责系统菜单表（sys_menu）的数据库操作
 * 包含菜单的增删改查，以及通过角色ID查询角色关联的菜单
 */
@Mapper
public interface SysMenuMapper {

    /**
     * 查询所有菜单列表
     * 按排序号升序排列
     *
     * @return 所有菜单列表
     */
    List<SysMenu> findAll();

    /**
     * 根据菜单ID查询菜单信息
     *
     * @param id 菜单ID
     * @return 菜单信息，不存在则返回null
     */
    SysMenu findById(Long id);

    /**
     * 根据角色ID查询该角色关联的菜单列表
     * 通过sys_role_menu中间表进行关联查询
     *
     * @param roleId 角色ID
     * @return 该角色拥有权限的菜单列表
     */
    List<SysMenu> findByRoleId(@Param("roleId") Long roleId);

    /**
     * 新增菜单
     *
     * @param menu 菜单信息
     * @return 影响行数
     */
    int insert(SysMenu menu);

    /**
     * 更新菜单信息
     * 仅更新非null字段
     *
     * @param menu 菜单信息
     * @return 影响行数
     */
    int update(SysMenu menu);

    /**
     * 根据ID删除菜单
     *
     * @param id 菜单ID
     * @return 影响行数
     */
    int deleteById(Long id);
}
