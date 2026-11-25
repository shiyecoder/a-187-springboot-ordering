package com.ordering.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ordering.common.PageResult;
import com.ordering.entity.Merchant;
import com.ordering.entity.SysRole;
import com.ordering.entity.SysUser;
import com.ordering.mapper.MerchantMapper;
import com.ordering.mapper.SysRoleMapper;
import com.ordering.mapper.SysUserMapper;
import com.ordering.mapper.SysUserRoleMapper;
import com.ordering.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 系统用户服务实现类
 * 实现用户登录认证、注册、信息管理、密码修改等核心业务逻辑
 * 登录采用MD5加密验证，注册时自动分配角色并关联商家信息
 */
@Service
public class SysUserServiceImpl implements SysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    @Autowired
    private MerchantMapper merchantMapper;

    /**
     * 用户登录认证
     * 验证流程：查询用户 -> 校验密码（MD5比对） -> 检查账号状态
     */
    @Override
    public SysUser login(String username, String password) {
        SysUser user = sysUserMapper.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户名不存在");
        }
        if (!user.getPassword().equals(DigestUtil.md5Hex(password))) {
            throw new RuntimeException("密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用，请联系管理员");
        }
        return user;
    }

    @Override
    public SysUser findById(Long id) {
        return sysUserMapper.findById(id);
    }

    @Override
    public SysUser findByUsername(String username) {
        return sysUserMapper.findByUsername(username);
    }

    /**
     * 分页条件查询用户列表
     * 使用PageHelper插件实现物理分页
     */
    @Override
    public PageResult<SysUser> findList(Integer pageNum, Integer pageSize, String username, String phone, Integer status, Integer userType) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysUser> list = sysUserMapper.findList(username, phone, status, userType);
        PageInfo<SysUser> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 用户注册
     * 处理流程：检查用户名唯一性 -> 密码MD5加密 -> 插入用户记录 -> 分配角色 -> 商家类型额外创建商家记录
     * roleType为1时注册为普通用户（userType=3），为2时注册为商家（userType=2）
     */
    @Override
    @Transactional
    public void register(SysUser user, Integer roleType) {
        SysUser existing = sysUserMapper.findByUsername(user.getUsername());
        if (existing != null) {
            throw new RuntimeException("用户名已存在");
        }
        user.setPassword(DigestUtil.md5Hex(user.getPassword()));
        if (roleType == 1) {
            user.setUserType(1);
        } else if (roleType == 2) {
            user.setUserType(2);
        }
        user.setStatus(1);
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        sysUserMapper.insert(user);

        // 根据roleType查找对应角色并建立关联
        String roleKey = (roleType == 1) ? "user" : "merchant";
        List<SysRole> roles = sysRoleMapper.findList(null, null);
        Long roleId = null;
        for (SysRole role : roles) {
            if (roleKey.equals(role.getRoleKey())) {
                roleId = role.getId();
                break;
            }
        }
        if (roleId != null) {
            sysUserRoleMapper.insert(user.getId(), roleId);
        }

        // 商家注册时额外创建商家记录，初始状态为审核中(2)
        if (roleType == 2) {
            Merchant merchant = new Merchant();
            merchant.setUserId(user.getId());
            merchant.setStoreName(user.getNickname() != null ? user.getNickname() + "的店铺" : "新店铺");
            merchant.setStatus(2);
            merchant.setRating(5.0);
            merchant.setMonthlySales(0);
            merchant.setMinPrice(0.0);
            merchant.setDeliveryFee(0.0);
            merchant.setCreateTime(new Date());
            merchant.setUpdateTime(new Date());
            merchantMapper.insert(merchant);
        }
    }

    /**
     * 管理员后台直接创建管理员账号
     * 与 register 区别：不创建商家、自动关联 admin 角色
     */
    @Override
    @Transactional
    public void createAdmin(SysUser user) {
        SysUser existing = sysUserMapper.findByUsername(user.getUsername());
        if (existing != null) {
            throw new RuntimeException("用户名已存在");
        }
        user.setPassword(DigestUtil.md5Hex(user.getPassword()));
        user.setUserType(3);
        if (user.getStatus() == null) user.setStatus(1);
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        sysUserMapper.insert(user);

        List<SysRole> roles = sysRoleMapper.findList(null, null);
        for (SysRole role : roles) {
            if ("admin".equals(role.getRoleKey())) {
                sysUserRoleMapper.insert(user.getId(), role.getId());
                break;
            }
        }
    }

    @Override
    public void update(SysUser user) {
        user.setUpdateTime(new Date());
        sysUserMapper.update(user);
    }

    /**
     * 修改密码
     * 先验证旧密码是否正确，再将新密码MD5加密后更新
     */
    @Override
    public void updatePassword(Long id, String oldPassword, String newPassword) {
        SysUser user = sysUserMapper.findById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!user.getPassword().equals(DigestUtil.md5Hex(oldPassword))) {
            throw new RuntimeException("原密码错误");
        }
        SysUser updateUser = new SysUser();
        updateUser.setId(id);
        updateUser.setPassword(DigestUtil.md5Hex(newPassword));
        updateUser.setUpdateTime(new Date());
        sysUserMapper.update(updateUser);
    }

    @Override
    public void deleteById(Long id) {
        sysUserMapper.deleteById(id);
    }

    @Override
    public int countTotal() {
        return sysUserMapper.countTotal();
    }

    @Override
    public int countByUserType(Integer userType) {
        return sysUserMapper.countByUserType(userType);
    }

    @Override
    public List<Map<String, Object>> countRecentDays(int days) {
        return sysUserMapper.countRecentDays(days);
    }
}
