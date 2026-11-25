package com.ordering.controller;

import com.ordering.common.Result;
import com.ordering.entity.SysMenu;
import com.ordering.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜单管理控制器
 * 提供系统菜单的增删改查功能，支持获取平面列表和树形结构两种格式
 * 菜单数据用于前端动态渲染导航栏，不同角色看到的菜单不同
 */
@RestController
@RequestMapping("/api/menus")
public class MenuController {

    @Autowired
    private SysMenuService sysMenuService;

    /**
     * 获取所有菜单（平面列表）
     * 返回不带层级嵌套的菜单列表，适用于菜单管理页面的表格展示
     *
     * @return 所有菜单的平面列表
     */
    @GetMapping
    public Result<List<SysMenu>> list() {
        List<SysMenu> menus = sysMenuService.findAll();
        return Result.success(menus);
    }

    /**
     * 获取菜单树形结构
     * 返回按父子关系组织的树形菜单数据，适用于菜单选择、导航栏渲染等场景
     *
     * @return 树形结构的菜单列表
     */
    @GetMapping("/tree")
    public Result<List<SysMenu>> tree() {
        List<SysMenu> menuTree = sysMenuService.findMenuTree();
        return Result.success(menuTree);
    }

    /**
     * 根据ID查询菜单详情
     *
     * @param id 菜单ID
     * @return 菜单详细信息
     */
    @GetMapping("/{id}")
    public Result<SysMenu> getById(@PathVariable Long id) {
        SysMenu menu = sysMenuService.findById(id);
        return Result.success(menu);
    }

    /**
     * 创建新菜单
     *
     * @param menu 菜单信息，包含menuName、parentId、path、component、menuType等字段
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody SysMenu menu) {
        sysMenuService.save(menu);
        return Result.success();
    }

    /**
     * 更新菜单信息
     *
     * @param id   菜单ID
     * @param menu 要更新的菜单信息
     * @return 操作结果
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody SysMenu menu) {
        menu.setId(id);
        sysMenuService.update(menu);
        return Result.success();
    }

    /**
     * 删除菜单
     * 删除菜单时应注意：如果该菜单下有子菜单，需要先删除子菜单
     *
     * @param id 菜单ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        sysMenuService.deleteById(id);
        return Result.success();
    }
}
