package com.ordering.controller;

import com.ordering.common.PageResult;
import com.ordering.common.Result;
import com.ordering.entity.SysUser;
import com.ordering.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户管理控制器
 * 提供系统用户的增删改查功能，主要由管理员使用
 * 支持分页查询、条件筛选、状态切换等用户管理操作
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private SysUserService sysUserService;

    /**
     * 分页查询用户列表
     * 支持按用户名、手机号、状态和用户类型进行条件筛选
     *
     * @param pageNum  当前页码，默认为第1页
     * @param pageSize 每页条数，默认每页10条
     * @param username 用户名（模糊查询，可选）
     * @param phone    手机号（模糊查询，可选）
     * @param status   账号状态：0-禁用，1-正常（可选）
     * @param userType 用户类型：1-普通用户，2-商家，3-管理员（可选）
     * @return 分页查询结果，包含总记录数和当前页数据列表
     */
    @GetMapping
    public Result<PageResult<SysUser>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer userType) {
        PageResult<SysUser> pageResult = sysUserService.findList(pageNum, pageSize, username, phone, status, userType);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询用户详情
     * 返回的用户信息中密码字段会被置空，确保安全性
     *
     * @param id 用户ID
     * @return 用户详细信息
     */
    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        SysUser user = sysUserService.findById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }

    /**
     * 管理员新增用户
     * 默认明文密码经 MD5 加密后保存。userType: 1-普通用户 2-商家 3-管理员
     *
     * @param user 要创建的用户信息（必须包含 username、password 与 userType）
     * @return 操作结果
     */
    @PostMapping
    public Result<?> create(@RequestBody SysUser user) {
        if (user.getUsername() == null || user.getUsername().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            return Result.error("密码不能为空");
        }
        Integer userType = user.getUserType();
        if (userType == null) {
            return Result.error("用户类型不能为空");
        }
        if (userType == 3) {
            sysUserService.createAdmin(user);
        } else if (userType == 2) {
            sysUserService.register(user, 2);
        } else {
            sysUserService.register(user, 1);
        }
        return Result.success();
    }

    /**
     * 更新用户信息
     * 管理员可以修改用户的昵称、手机号、邮箱、性别、状态、用户类型等信息
     *
     * @param id   用户ID
     * @param user 要更新的用户信息
     * @return 操作结果
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody SysUser user) {
        user.setId(id);
        sysUserService.update(user);
        return Result.success();
    }

    /**
     * 切换用户账号状态
     * 启用或禁用用户账号，禁用后用户将无法登录系统
     *
     * @param id 用户ID
     * @return 操作结果
     */
    @PutMapping("/{id}/status")
    public Result<?> toggleStatus(@PathVariable Long id) {
        SysUser user = sysUserService.findById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        SysUser updateUser = new SysUser();
        updateUser.setId(id);
        updateUser.setStatus(user.getStatus() == 1 ? 0 : 1);
        sysUserService.update(updateUser);
        return Result.success();
    }

    /**
     * 删除用户
     * 根据用户ID删除指定用户，同时会清除该用户的角色关联等数据
     *
     * @param id 用户ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        sysUserService.deleteById(id);
        return Result.success();
    }
}
