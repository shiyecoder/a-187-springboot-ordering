package com.ordering.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ordering.common.PageResult;
import com.ordering.entity.SysRole;
import com.ordering.mapper.SysRoleMapper;
import com.ordering.mapper.SysRoleMenuMapper;
import com.ordering.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 系统角色服务实现类
 * 实现角色的增删改查及菜单权限分配功能
 * 权限分配采用先删后增策略，确保角色菜单关联的一致性
 */
@Service
public class SysRoleServiceImpl implements SysRoleService {

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysRoleMenuMapper sysRoleMenuMapper;

    @Override
    public SysRole findById(Long id) {
        return sysRoleMapper.findById(id);
    }

    /**
     * 分页条件查询角色列表
     * 使用PageHelper插件实现物理分页
     */
    @Override
    public PageResult<SysRole> findList(Integer pageNum, Integer pageSize, String roleName, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysRole> list = sysRoleMapper.findList(roleName, status);
        PageInfo<SysRole> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public void save(SysRole role) {
        role.setCreateTime(new Date());
        role.setUpdateTime(new Date());
        sysRoleMapper.insert(role);
    }

    @Override
    public void update(SysRole role) {
        role.setUpdateTime(new Date());
        sysRoleMapper.update(role);
    }

    @Override
    public void deleteById(Long id) {
        sysRoleMapper.deleteById(id);
    }

    /**
     * 为角色分配菜单权限
     * 采用先删除再批量插入的策略，保证角色与菜单关联关系的完整性
     */
    @Override
    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        sysRoleMenuMapper.deleteByRoleId(roleId);
        if (menuIds != null && !menuIds.isEmpty()) {
            sysRoleMenuMapper.insertBatch(roleId, menuIds);
        }
    }

    @Override
    public List<Long> getMenuIdsByRoleId(Long roleId) {
        return sysRoleMenuMapper.findMenuIdsByRoleId(roleId);
    }
}
