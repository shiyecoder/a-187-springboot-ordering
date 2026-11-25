package com.ordering.controller;

import com.ordering.common.PageResult;
import com.ordering.common.Result;
import com.ordering.entity.SysRole;
import com.ordering.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理控制器
 * 提供系统角色的增删改查功能，以及角色与菜单的权限分配操作
 * 通过角色控制不同用户可以访问的系统菜单和功能模块
 */
@RestController
@RequestMapping("/api/roles")
public class RoleController {

    @Autowired
    private SysRoleService sysRoleService;

    /**
     * 分页查询角色列表
     * 支持按角色名称和状态进行条件筛选
     *
     * @param pageNum  当前页码，默认为第1页
     * @param pageSize 每页条数，默认每页10条
     * @param roleName 角色名称（模糊查询，可选）
     * @param status   角色状态：0-禁用，1-正常（可选）
     * @return 分页查询结果
     */
    @GetMapping
    public Result<PageResult<SysRole>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) Integer status) {
        PageResult<SysRole> pageResult = sysRoleService.findList(pageNum, pageSize, roleName, status);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询角色详情
     *
     * @param id 角色ID
     * @return 角色详细信息
     */
    @GetMapping("/{id}")
    public Result<SysRole> getById(@PathVariable Long id) {
        SysRole role = sysRoleService.findById(id);
        return Result.success(role);
    }

    /**
     * 创建新角色
     *
     * @param role 角色信息，包含roleName、roleKey、status、remark等字段
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody SysRole role) {
        sysRoleService.save(role);
        return Result.success();
    }

    /**
     * 更新角色信息
     *
     * @param id   角色ID
     * @param role 要更新的角色信息
     * @return 操作结果
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody SysRole role) {
        role.setId(id);
        sysRoleService.update(role);
        return Result.success();
    }

    /**
     * 删除角色
     * 删除角色前应确保没有用户关联该角色
     *
     * @param id 角色ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        sysRoleService.deleteById(id);
        return Result.success();
    }

    /**
     * 为角色分配菜单权限
     * 设置角色可以访问的菜单列表，实现基于角色的权限控制
     * 传入的菜单ID列表将替换该角色原有的所有菜单权限
     *
     * @param id      角色ID
     * @param menuIds 要分配给该角色的菜单ID列表
     * @return 操作结果
     */
    @PostMapping("/{id}/menus")
    public Result<?> assignMenus(@PathVariable Long id, @RequestBody List<Long> menuIds) {
        sysRoleService.assignMenus(id, menuIds);
        return Result.success();
    }

    /**
     * 查询角色已分配的菜单ID列表
     * 用于角色编辑页面回显已勾选的菜单项
     *
     * @param id 角色ID
     * @return 该角色关联的所有菜单ID列表
     */
    @GetMapping("/{id}/menus")
    public Result<List<Long>> getMenuIds(@PathVariable Long id) {
        List<Long> menuIds = sysRoleService.getMenuIdsByRoleId(id);
        return Result.success(menuIds);
    }
}
