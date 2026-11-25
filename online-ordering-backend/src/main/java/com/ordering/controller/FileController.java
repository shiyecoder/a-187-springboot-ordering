package com.ordering.controller;

import com.ordering.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 文件上传控制器
 * 提供通用的文件上传功能，用于上传菜品图片、店铺Logo、评价图片等
 * 上传的文件保存到本地磁盘，返回可访问的URL路径
 * 此接口路径 /api/file/** 已在拦截器中排除，支持免登录上传（如注册页面上传头像）
 */
@RestController
@RequestMapping("/api/file")
public class FileController {

    /** 文件上传保存路径，从配置文件读取，默认为D盘指定目录 */
    @Value("${file.upload-path:./uploads/}")
    private String uploadPath;

    /**
     * 上传文件
     * 接收前端上传的文件，使用UUID重命名以避免文件名冲突
     * 文件保存到服务器本地磁盘，返回可通过HTTP访问的文件URL
     *
     * @param file 上传的文件（MultipartFile格式）
     * @return 上传成功返回文件的访问URL路径（如：/uploads/xxx.jpg）
     * @throws IOException 文件保存过程中发生IO异常时抛出
     */
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            return Result.error("请选择要上传的文件");
        }

        /* 获取原始文件名的后缀 */
        String originalFilename = file.getOriginalFilename();
        String suffix = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        /* 使用UUID生成唯一文件名，防止重名覆盖 */
        String newFilename = UUID.randomUUID().toString() + suffix;

        /* 如果上传目录不存在则自动创建 */
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        /* 将文件写入磁盘 */
        file.transferTo(new File(uploadPath + newFilename));

        /* 返回文件的HTTP访问路径 */
        String fileUrl = "/uploads/" + newFilename;
        return Result.success("上传成功", fileUrl);
    }
}
