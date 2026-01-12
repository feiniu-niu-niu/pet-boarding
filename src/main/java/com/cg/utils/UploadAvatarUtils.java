package com.cg.utils;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 文件上传工具类
 * 
 * @author zeng
 * @since 2025-11-30
 */
public class UploadAvatarUtils {

    // 基础路径：C:\Users\曾燕玲\Desktop\graduation-project\img
    private static final String BASE_DIR = "C:\\Users\\曾燕玲\\Desktop\\graduation-project\\img";
    
    // 允许的图片类型
    private static final String[] ALLOWED_EXTENSIONS = {".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp"};

    /**
     * 获取上传目录的绝对路径
     */
    private static String getUploadBaseDir() {
        return BASE_DIR;
    }

    /**
     * 上传用户头像
     * 
     * @param file 上传的文件
     * @return 文件访问路径，如：/img/user/xxx.jpg
     * @throws IOException 文件操作异常
     */
    public static String uploadUserAvatar(MultipartFile file) throws IOException {
        return uploadFile(file, "user");
    }

    /**
     * 上传宠物头像
     * 
     * @param file 上传的文件
     * @return 文件访问路径，如：/img/pet/xxx.jpg
     * @throws IOException 文件操作异常
     */
    public static String uploadPetAvatar(MultipartFile file) throws IOException {
        return uploadFile(file, "pet");
    }

    /**
     * 通用文件上传方法
     * 
     * @param file 上传的文件
     * @param subDir 子目录（user 或 pet）
     * @return 文件访问路径
     * @throws IOException 文件操作异常
     */
    private static String uploadFile(MultipartFile file, String subDir) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        // 验证文件类型
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        String extension = getFileExtension(originalFilename);
        if (!isAllowedExtension(extension)) {
            throw new IllegalArgumentException("不支持的文件类型，仅支持: " + String.join(", ", ALLOWED_EXTENSIONS));
        }

        // 创建目录（使用绝对路径）
        String uploadDir = getUploadBaseDir() + File.separator + subDir;
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // 生成唯一文件名
        String fileName = UUID.randomUUID().toString() + extension;
        Path filePath = uploadPath.resolve(fileName);

        // 保存文件
        file.transferTo(filePath.toFile());

        // 返回访问路径（使用 / 作为路径分隔符，适用于 URL）
        return "/img/" + subDir + "/" + fileName;
    }

    /**
     * 获取文件扩展名
     */
    private static String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return "";
        }
        return filename.substring(lastDotIndex).toLowerCase();
    }

    /**
     * 检查文件扩展名是否允许
     */
    private static boolean isAllowedExtension(String extension) {
        for (String allowed : ALLOWED_EXTENSIONS) {
            if (allowed.equalsIgnoreCase(extension)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 删除文件
     * 
     * @param filePath 文件路径，如：/img/user/xxx.jpg
     * @return 是否删除成功
     */
    public static boolean deleteFile(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return false;
        }

        try {
            // 移除开头的 /，转换为系统路径
            String systemPath = filePath.startsWith("/") ? filePath.substring(1) : filePath;
            systemPath = systemPath.replace("/", File.separator);
            
            // 如果路径以 img 开头，构建完整的绝对路径
            if (systemPath.startsWith("img")) {
                systemPath = BASE_DIR + File.separator + systemPath.substring(4); // 跳过 "img/"
            }
            
            Path path = Paths.get(systemPath);
            if (Files.exists(path)) {
                Files.delete(path);
                return true;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }
}
