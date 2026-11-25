package com.ordering.controller;

import com.ordering.common.Result;
import com.ordering.entity.SysMenu;
import com.ordering.entity.SysUser;
import com.ordering.service.SysMenuService;
import com.ordering.service.SysUserService;
import com.ordering.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.util.*;

/**
 * 认证控制器
 * 处理用户登录、注册、获取用户信息、修改密码、更新个人资料和上传头像等操作
 * 此接口路径 /api/auth/** 已在拦截器中排除，无需登录即可访问登录和注册接口
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private SysMenuService sysMenuService;

    /** 文件上传路径，从配置文件中读取 */
    @Value("${file.upload-path:./uploads/}")
    private String uploadPath;

    /**
     * 用户登录
     * 验证用户名和密码，登录成功后返回JWT令牌、用户信息和该用户拥有权限的菜单列表
     * 前端收到令牌后需保存，并在后续请求的Authorization头中携带
     *
     * @param params 登录参数，包含username（用户名）和password（密码）
     * @return 登录成功返回token、用户信息和菜单列表
     */
    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");

        SysUser user = sysUserService.login(username, password);

        /* 生成JWT令牌 */
        String token = JwtUtil.generateToken(user.getId(), user.getUsername(), user.getUserType());

        /* 根据用户角色获取对应的菜单树 */
        List<SysMenu> menus = new ArrayList<>();
        if (user.getRoleId() != null) {
            menus = sysMenuService.findMenuTreeByRoleId(user.getRoleId());
        }

        /* 组装返回数据 */
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        user.setPassword(null);
        // 哈希不外泄，前端通过单独接口查询是否已设置
        user.setPayPassword(null);
        data.put("user", user);
        data.put("menus", menus);

        return Result.success("登录成功", data);
    }

    /**
     * 用户注册
     * 支持普通用户和商家两种角色的注册，注册成功后自动分配对应角色
     * 商家注册后还会自动创建商家信息记录，初始状态为审核中
     *
     * @param params 注册参数，包含用户基本信息和roleType（角色类型：1-普通用户，2-商家）
     * @return 注册结果
     */
    @PostMapping("/register")
    public Result<?> register(@RequestBody Map<String, Object> params) {
        SysUser user = new SysUser();
        user.setUsername((String) params.get("username"));
        user.setPassword((String) params.get("password"));
        user.setNickname((String) params.get("nickname"));
        user.setPhone((String) params.get("phone"));
        user.setEmail((String) params.get("email"));

        Integer roleType = 1;
        if (params.get("roleType") != null) {
            roleType = Integer.valueOf(params.get("roleType").toString());
        }

        sysUserService.register(user, roleType);
        return Result.success("注册成功", null);
    }

    /**
     * 获取当前登录用户信息
     * 根据JWT令牌中的用户ID查询最新的用户信息（密码字段会被置空）
     *
     * @param request HTTP请求对象，从中获取拦截器设置的userId属性
     * @return 当前登录用户的详细信息
     */
    @GetMapping("/info")
    public Result<?> info(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        SysUser user = sysUserService.findById(userId);
        if (user != null) {
            user.setPassword(null);
            // 仅清除哈希，前端可根据 payPassword 是否非空判断是否已设置（响应中已置 null/空即未设置）
            user.setPayPassword(null);
        }
        return Result.success(user);
    }

    /**
     * 修改登录密码
     * 需要提供旧密码进行验证，验证通过后才能设置新密码
     *
     * @param params  包含oldPassword（旧密码）和newPassword（新密码）
     * @param request HTTP请求对象
     * @return 修改结果
     */
    @PutMapping("/password")
    public Result<?> updatePassword(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        sysUserService.updatePassword(userId, oldPassword, newPassword);
        return Result.success("密码修改成功", null);
    }

    /**
     * 更新个人资料
     * 允许用户修改昵称、手机号、邮箱、性别和头像等基本信息
     *
     * @param params  包含要更新的字段：nickname、phone、email、gender、avatar
     * @param request HTTP请求对象
     * @return 更新结果
     */
    @PutMapping("/profile")
    public Result<?> updateProfile(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        SysUser user = new SysUser();
        user.setId(userId);
        if (params.get("nickname") != null) {
            user.setNickname((String) params.get("nickname"));
        }
        if (params.get("phone") != null) {
            user.setPhone((String) params.get("phone"));
        }
        if (params.get("email") != null) {
            user.setEmail((String) params.get("email"));
        }
        if (params.get("gender") != null) {
            user.setGender(Integer.valueOf(params.get("gender").toString()));
        }
        if (params.get("avatar") != null) {
            user.setAvatar((String) params.get("avatar"));
        }
        sysUserService.update(user);
        return Result.success("资料更新成功", null);
    }

    /**
     * 上传用户头像
     * 接收上传的图片文件，使用UUID重命名后保存到上传目录
     * 保存成功后同时更新用户的头像路径字段
     *
     * @param file    上传的头像图片文件
     * @param request HTTP请求对象
     * @return 上传成功返回头像的访问URL路径
     * @throws IOException 文件保存失败时抛出
     */
    @PostMapping("/avatar")
    public Result<?> uploadAvatar(@RequestParam("file") MultipartFile file, HttpServletRequest request) throws IOException {
        Long userId = (Long) request.getAttribute("userId");

        if (file.isEmpty()) {
            return Result.error("请选择要上传的文件");
        }

        /* 生成UUID文件名，避免文件名冲突 */
        String originalFilename = file.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        String newFilename = UUID.randomUUID().toString() + suffix;

        /* 确保上传目录存在 */
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        /* 保存文件到磁盘 */
        file.transferTo(new File(uploadPath + newFilename));

        /* 更新用户头像路径 */
        String avatarUrl = "/uploads/" + newFilename;
        SysUser user = new SysUser();
        user.setId(userId);
        user.setAvatar(avatarUrl);
        sysUserService.update(user);

        return Result.success("头像上传成功", avatarUrl);
    }
}
