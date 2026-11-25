package com.ordering.service.impl;

import com.ordering.entity.SysMenu;
import com.ordering.mapper.SysMenuMapper;
import com.ordering.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 系统菜单服务实现类
 * 实现菜单的增删改查及树形结构构建功能
 * 树形结构构建采用递归方式，以parentId=0的菜单作为根节点
 */
@Service
public class SysMenuServiceImpl implements SysMenuService {

    @Autowired
    private SysMenuMapper sysMenuMapper;

    @Override
    public List<SysMenu> findAll() {
        return sysMenuMapper.findAll();
    }

    /**
     * 构建完整的菜单树形结构
     * 获取所有菜单后，筛选parentId=0的作为根节点，递归填充子菜单
     */
    @Override
    public List<SysMenu> findMenuTree() {
        List<SysMenu> allMenus = sysMenuMapper.findAll();
        return buildTree(allMenus);
    }

    /**
     * 根据角色ID构建该角色可访问的菜单树
     * 先查询角色关联的所有菜单，再构建树形结构
     */
    @Override
    public List<SysMenu> findMenuTreeByRoleId(Long roleId) {
        List<SysMenu> roleMenus = sysMenuMapper.findByRoleId(roleId);
        return buildTree(roleMenus);
    }

    @Override
    public SysMenu findById(Long id) {
        return sysMenuMapper.findById(id);
    }

    @Override
    public void save(SysMenu menu) {
        menu.setCreateTime(new Date());
        menu.setUpdateTime(new Date());
        sysMenuMapper.insert(menu);
    }

    @Override
    public void update(SysMenu menu) {
        menu.setUpdateTime(new Date());
        sysMenuMapper.update(menu);
    }

    @Override
    public void deleteById(Long id) {
        sysMenuMapper.deleteById(id);
    }

    /**
     * 将平铺的菜单列表构建为树形结构
     * 筛选parentId为0的菜单作为根节点，递归地为每个节点查找并设置子节点
     *
     * @param allMenus 所有菜单的平铺列表
     * @return 树形结构的菜单列表
     */
    private List<SysMenu> buildTree(List<SysMenu> allMenus) {
        List<SysMenu> tree = new ArrayList<>();
        for (SysMenu menu : allMenus) {
            if (menu.getParentId() == null || menu.getParentId() == 0) {
                menu.setChildren(getChildren(menu.getId(), allMenus));
                tree.add(menu);
            }
        }
        return tree;
    }

    /**
     * 递归获取指定父菜单的所有子菜单
     *
     * @param parentId 父菜单ID
     * @param allMenus 所有菜单的平铺列表
     * @return 子菜单列表
     */
    private List<SysMenu> getChildren(Long parentId, List<SysMenu> allMenus) {
        List<SysMenu> children = new ArrayList<>();
        for (SysMenu menu : allMenus) {
            if (parentId.equals(menu.getParentId())) {
                menu.setChildren(getChildren(menu.getId(), allMenus));
                children.add(menu);
            }
        }
        return children;
    }
}
