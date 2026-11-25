package com.office.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * 上传文件的读取控制器。
 *
 * 为什么不直接用 &lt;mvc:resources&gt;：
 * Servlet 3.1 之后 Spring 的 ResourceHttpRequestHandler 会调用
 * {@code HttpServletResponse.setContentLengthLong(long)}，而 Tomcat 7（Servlet 3.0）
 * 没有这个方法，会抛 NoSuchMethodError；另外 {@code file:./uploads/} 这种相对路径
 * 在不同容器/工作目录下解析结果不一致，容易出现部署后图片 404。
 *
 * 这里改成手动读流返回，路径统一由 {@code file.upload.path} 决定，
 * 与上传落盘用的是同一个配置，保证「传上去」和「读得到」始终一致。
 */
@Controller
public class StaticFileController {

    /** 上传根目录，来自 db.properties 的 file.upload.path */
    @Value("${file.upload.path}")
    private String uploadPath;

    /**
     * 解析上传根目录的绝对路径。
     * 配置成相对路径时基于 JVM 工作目录解析，避免不同启动方式下指向不同位置。
     */
    private File uploadRoot() {
        File root = new File(uploadPath);
        if (!root.isAbsolute()) {
            root = new File(System.getProperty("user.dir"), uploadPath);
        }
        return root;
    }

    /**
     * 读取 /uploads/** 下的文件。
     * 只允许读取上传目录内的文件，防止 ../ 目录穿越。
     */
    @GetMapping("/uploads/**")
    public void serve(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String uri = request.getRequestURI();
        String relative = uri.substring(uri.indexOf("/uploads/") + "/uploads/".length());

        if (relative.isEmpty() || relative.contains("..") || relative.contains("\\")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        File root = uploadRoot();
        File file = new File(root, relative);
        // 再校验一次：解析后的路径必须仍在根目录内
        if (!file.getCanonicalPath().startsWith(root.getCanonicalPath())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if (!file.exists() || !file.isFile()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String name = file.getName().toLowerCase();
        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
            response.setContentType("image/jpeg");
        } else if (name.endsWith(".png")) {
            response.setContentType("image/png");
        } else if (name.endsWith(".webp")) {
            response.setContentType("image/webp");
        } else if (name.endsWith(".gif")) {
            response.setContentType("image/gif");
        } else {
            response.setContentType("application/octet-stream");
        }
        // 用 setContentLength(int) 而不是 setContentLengthLong，兼容 Tomcat 7
        response.setContentLength((int) file.length());
        response.setHeader("Cache-Control", "public, max-age=86400");

        try (InputStream in = new FileInputStream(file);
             OutputStream out = response.getOutputStream()) {
            byte[] buffer = new byte[8192];
            int len;
            while ((len = in.read(buffer)) != -1) {
                out.write(buffer, 0, len);
            }
            out.flush();
        }
    }
}
