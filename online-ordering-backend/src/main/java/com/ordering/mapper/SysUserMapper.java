package com.ordering.mapper;

import com.ordering.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 系统用户Mapper接口
 * 负责系统用户表（sys_user）的数据库操作
 * 包含用户的增删改查、统计等功能
 */
@Mapper
public interface SysUserMapper {

    /**
     * 根据用户名查询用户信息
     * 用于登录验证，会关联查询角色信息
     *
     * @param username 用户名
     * @return 用户信息（包含角色名称和角色ID），不存在则返回null
     */
    SysUser findByUsername(String username);

    /**
     * 根据用户ID查询用户信息
     *
     * @param id 用户ID
     * @return 用户信息（包含角色名称和角色ID），不存在则返回null
     */
    SysUser findById(Long id);

    /**
     * 条件查询用户列表
     * 支持按用户名、手机号、状态、用户类型进行筛选
     *
     * @param username 用户名（模糊匹配，可为null）
     * @param phone    手机号（模糊匹配，可为null）
     * @param status   账号状态（精确匹配，可为null）
     * @param userType 用户类型（精确匹配，可为null）
     * @return 符合条件的用户列表
     */
    List<SysUser> findList(@Param("username") String username,
                           @Param("phone") String phone,
                           @Param("status") Integer status,
                           @Param("userType") Integer userType);

    /**
     * 新增用户
     *
     * @param user 用户信息
     * @return 影响行数
     */
    int insert(SysUser user);

    /**
     * 更新用户信息
     * 仅更新非null字段
     *
     * @param user 用户信息
     * @return 影响行数
     */
    int update(SysUser user);

    /**
     * 根据ID删除用户
     *
     * @param id 用户ID
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 统计用户总数
     *
     * @return 用户总数
     */
    int countTotal();

    /**
     * 按用户类型统计用户数量
     *
     * @param userType 用户类型：1-管理员，2-商家，3-普通用户
     * @return 对应类型的用户数量
     */
    int countByUserType(Integer userType);

    /**
     * 统计近N天每天新增用户数
     * 用于数据统计图表展示
     *
     * @param days 天数
     * @return 日期和对应新增用户数的列表，每项包含date和count字段
     */
    List<Map<String, Object>> countRecentDays(@Param("days") int days);
}
