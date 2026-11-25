package com.ordering.service;

import com.ordering.common.PageResult;
import com.ordering.entity.SysUser;

import java.util.List;
import java.util.Map;

/**
 * 系统用户服务接口
 * 提供系统用户相关的业务逻辑操作，包括登录认证、注册、用户管理、密码修改和统计等功能
 */
public interface SysUserService {

    /**
     * 用户登录认证
     * 根据用户名和密码进行身份验证
     *
     * @param username 用户名
     * @param password 密码（明文）
     * @return 登录成功返回用户信息，包含角色等关联数据
     * @throws RuntimeException 用户名不存在、密码错误或账号被禁用时抛出异常
     */
    SysUser login(String username, String password);

    /**
     * 根据ID查询用户信息
     *
     * @param id 用户ID
     * @return 用户信息，不存在则返回null
     */
    SysUser findById(Long id);

    /**
     * 根据用户名查询用户信息
     *
     * @param username 用户名
     * @return 用户信息，不存在则返回null
     */
    SysUser findByUsername(String username);

    /**
     * 分页条件查询用户列表
     *
     * @param pageNum  当前页码
     * @param pageSize 每页条数
     * @param username 用户名（模糊查询，可为null）
     * @param phone    手机号（模糊查询，可为null）
     * @param status   账号状态（可为null）
     * @param userType 用户类型（可为null）
     * @return 分页查询结果
     */
    PageResult<SysUser> findList(Integer pageNum, Integer pageSize, String username, String phone, Integer status, Integer userType);

    /**
     * 用户注册
     * 支持普通用户和商家两种类型的注册
     *
     * @param user     用户信息
     * @param roleType 角色类型：1-普通用户，2-商家
     * @throws RuntimeException 用户名已存在时抛出异常
     */
    void register(SysUser user, Integer roleType);

    /**
     * 管理员后台直接创建管理员账号
     * 不走 register 流程：仅做 username 唯一校验、密码 MD5 加密后入库，
     * 并自动关联 admin 角色（若存在）
     *
     * @param user 用户信息（必须包含 username、password）
     */
    void createAdmin(SysUser user);

    /**
     * 更新用户信息
     *
     * @param user 用户信息（需包含用户ID）
     */
    void update(SysUser user);

    /**
     * 修改用户密码
     *
     * @param id          用户ID
     * @param oldPassword 旧密码（明文）
     * @param newPassword 新密码（明文）
     * @throws RuntimeException 旧密码验证失败时抛出异常
     */
    void updatePassword(Long id, String oldPassword, String newPassword);

    /**
     * 根据ID删除用户
     *
     * @param id 用户ID
     */
    void deleteById(Long id);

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
     * @param days 统计的天数
     * @return 日期和对应新增用户数的列表，每项包含date和count字段
     */
    List<Map<String, Object>> countRecentDays(int days);
}
