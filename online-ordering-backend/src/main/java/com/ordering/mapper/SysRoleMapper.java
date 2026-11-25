package com.ordering.mapper;

import com.ordering.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统角色Mapper接口
 * 负责系统角色表（sys_role）的数据库操作
 * 包含角色的增删改查，以及通过用户ID查询关联角色
 */
@Mapper
public interface SysRoleMapper {

    /**
     * 根据角色ID查询角色信息
     *
     * @param id 角色ID
     * @return 角色信息，不存在则返回null
     */
    SysRole findById(Long id);

    /**
     * 条件查询角色列表
     * 支持按角色名称、状态进行筛选
     *
     * @param roleName 角色名称（模糊匹配，可为null）
     * @param status   角色状态（精确匹配，可为null）
     * @return 符合条件的角色列表
     */
    List<SysRole> findList(@Param("roleName") String roleName,
                           @Param("status") Integer status);

    /**
     * 根据用户ID查询其关联的角色列表
     * 通过sys_user_role中间表进行关联查询
     *
     * @param userId 用户ID
     * @return 该用户关联的角色列表
     */
    List<SysRole> findByUserId(Long userId);

    /**
     * 新增角色
     *
     * @param role 角色信息
     * @return 影响行数
     */
    int insert(SysRole role);

    /**
     * 更新角色信息
     * 仅更新非null字段
     *
     * @param role 角色信息
     * @return 影响行数
     */
    int update(SysRole role);

    /**
     * 根据ID删除角色
     *
     * @param id 角色ID
     * @return 影响行数
     */
    int deleteById(Long id);
}
