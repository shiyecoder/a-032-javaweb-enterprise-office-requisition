package com.office.controller;

import com.office.util.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * 文件上传控制器
 * 处理图片等文件的上传操作
 * 文件保存到D盘根目录
 */
@RestController
@RequestMapping("/api/file")
public class FileController {

    /**
     * 文件上传根目录，来自 db.properties 的 file.upload.path。
     * 配成相对路径时基于 JVM 工作目录解析，与 StaticFileController 的读取逻辑保持一致。
     */
    @Value("${file.upload.path}")
    private String uploadPath;

    /** 解析出上传目录的绝对路径，并确保目录存在 */
    private File uploadRoot() {
        File root = new File(uploadPath);
        if (!root.isAbsolute()) {
            root = new File(System.getProperty("user.dir"), uploadPath);
        }
        if (!root.exists()) {
            root.mkdirs();
        }
        return root;
    }

    /**
     * 文件上传
     * @param file 上传的文件
     * @return 文件访问路径
     */
    @PostMapping("/upload")
    public Result upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择要上传的文件");
        }
        try {
            // 按日期创建子目录
            String datePath = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
            File dir = new File(uploadRoot(), datePath);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 生成唯一文件名
            String originalName = file.getOriginalFilename();
            String ext = originalName != null ? originalName.substring(originalName.lastIndexOf(".")) : ".jpg";
            String fileName = UUID.randomUUID().toString().replace("-", "") + ext;

            // 保存文件
            File destFile = new File(dir, fileName);
            file.transferTo(destFile);

            // 返回文件访问路径
            String fileUrl = "/uploads/" + datePath + "/" + fileName;
            return Result.success("上传成功", fileUrl);
        } catch (IOException e) {
            return Result.error("上传失败: " + e.getMessage());
        }
    }
}
