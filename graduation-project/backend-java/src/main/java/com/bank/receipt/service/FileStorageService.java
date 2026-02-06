package com.bank.receipt.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * 文件存储服务
 * 负责处理文件上传、存储和访问
 */
@Slf4j
@Service
public class FileStorageService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    /**
     * 存储上传的文件
     * 
     * @param file 上传的文件
     * @param receiptId 回单ID（用于文件命名）
     * @return 相对路径（相对于upload-dir）
     */
    public String storeFile(MultipartFile file, String receiptId) {
        try {
            // 确保上传目录存在
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
                log.info("Created upload directory: {}", uploadPath.toAbsolutePath());
            }

            // 获取原始文件扩展名
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            // 生成唯一文件名：receiptId + 扩展名
            String filename = receiptId + extension;
            Path targetPath = uploadPath.resolve(filename);

            // 保存文件（如果已存在则覆盖）
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            log.info("File stored successfully: {} -> {}", originalFilename, targetPath.toAbsolutePath());

            // 返回相对路径（文件名）
            return filename;

        } catch (IOException e) {
            log.error("Failed to store file for receiptId: {}, error: {}", receiptId, e.getMessage(), e);
            throw new RuntimeException("Failed to store file: " + e.getMessage(), e);
        }
    }

    /**
     * 删除文件
     * 
     * @param filePath 相对路径
     */
    public void deleteFile(String filePath) {
        try {
            if (filePath == null || filePath.isEmpty()) {
                return;
            }

            Path path = Paths.get(uploadDir).resolve(filePath);
            Files.deleteIfExists(path);
            log.info("File deleted: {}", path.toAbsolutePath());

        } catch (IOException e) {
            log.error("Failed to delete file: {}, error: {}", filePath, e.getMessage(), e);
        }
    }

    /**
     * 获取文件的完整路径
     * 
     * @param filePath 相对路径
     * @return 完整路径
     */
    public Path getFilePath(String filePath) {
        return Paths.get(uploadDir).resolve(filePath);
    }
}
