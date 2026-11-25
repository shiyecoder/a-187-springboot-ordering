package com.ordering.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户角色关联Mapper接口
 * 负责用户角色关联表（sys_user_role）的数据库操作
 * 用于维护用户与角色的多对多关系
 */
@Mapper
public interface SysUserRoleMapper {

    /**
     * 新增用户角色关联记录
     *
     * @param userId 用户ID
     * @param roleId 角色ID
     * @return 影响行数
     */
    int insert(@Param("userId") Long userId, @Param("roleId") Long roleId);

    /**
     * 根据用户ID删除所有角色关联
     * 通常在重新分配角色前调用
     *
     * @param userId 用户ID
     * @return 影响行数
     */
    int deleteByUserId(Long userId);

    /**
     * 根据用户ID查询其关联的所有角色ID
     *
     * @param userId 用户ID
     * @return 角色ID列表
     */
    List<Long> findRoleIdsByUserId(Long userId);
}
