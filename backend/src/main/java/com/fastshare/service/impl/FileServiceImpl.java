package com.fastshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fastshare.entity.File;
import com.fastshare.exception.BusinessException;
import com.fastshare.mapper.FileMapper;
import com.fastshare.service.FileService;
import com.fastshare.service.OperationLogService;
import com.fastshare.utils.IpUtils;
import com.fastshare.vo.FileUploadVO;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 文件服务实现类
 */
@Service
public class FileServiceImpl extends ServiceImpl<FileMapper, File> implements FileService {

    @Value("${fastshare.file.storage-path}")
    private String storagePath;

    @Value("${fastshare.file.allowed-types}")
    private String allowedTypes;

    @Value("${fastshare.file.max-size}")
    private Long maxFileSize;

    private final OperationLogService operationLogService;
    private final IpUtils ipUtils;

    public FileServiceImpl(OperationLogService operationLogService, IpUtils ipUtils) {
        this.operationLogService = operationLogService;
        this.ipUtils = ipUtils;
    }

    @Override
    public File uploadFile(MultipartFile file, FileUploadVO fileUploadVO, String deviceId, String ipAddress) {
        // 检查文件是否为空
        if (file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }

        // 检查文件大小
        if (file.getSize() > maxFileSize) {
            throw new BusinessException("文件大小超过限制");
        }

        // 检查文件类型
        String fileType = FilenameUtils.getExtension(file.getOriginalFilename()).toLowerCase();
        if (!isFileTypeAllowed(fileType)) {
            throw new BusinessException("不支持的文件类型");
        }

        // 计算文件哈希值
        String fileHash;
        try {
            fileHash = DigestUtils.md5DigestAsHex(file.getInputStream());
        } catch (IOException e) {
            throw new BusinessException("文件读取失败");
        }

        // 检查文件是否已存在（秒传）
        File existFile = getByFileHash(fileHash);
        if (existFile != null) {
            // 更新文件信息
            existFile.setDownloadCount(existFile.getDownloadCount() + 1);
            updateById(existFile);
            
            // 记录操作日志
            operationLogService.recordLog(deviceId, ipAddress, "UPLOAD", 
                file.getOriginalFilename(), 1, null, file.getSize(), null);
            
            return existFile;
        }

        // 生成存储路径
        String fileName = file.getOriginalFilename();
        String storageFileName = UUID.randomUUID() + "." + fileType;
        String relativePath = LocalDateTime.now().getYear() + "/" + 
                             LocalDateTime.now().getMonthValue() + "/" + 
                             LocalDateTime.now().getDayOfMonth() + "/";
        String fullPath = storagePath + relativePath;

        // 创建目录
        try {
            Files.createDirectories(Paths.get(fullPath));
        } catch (IOException e) {
            throw new BusinessException("创建目录失败");
        }

        // 保存文件
        Path filePath = Paths.get(fullPath + storageFileName);
        try {
            file.transferTo(filePath);
        } catch (IOException e) {
            throw new BusinessException("文件保存失败");
        }

        // 保存文件信息到数据库
        File newFile = new File();
        newFile.setFileName(fileName);
        newFile.setFileSize(file.getSize());
        newFile.setFileType(fileType);
        newFile.setFileHash(fileHash);
        newFile.setStoragePath(relativePath + storageFileName);
        newFile.setUploaderDeviceId(deviceId);
        newFile.setUploaderIp(ipAddress);
        newFile.setDownloadCount(0);
        newFile.setIsPublic(fileUploadVO.getIsPublic() != null ? fileUploadVO.getIsPublic() : 1);
        newFile.setDownloadCode(fileUploadVO.getDownloadCode());
        newFile.setStatus(1);
        
        // 设置过期时间
        if (fileUploadVO.getExpireTime() != null && fileUploadVO.getExpireTime() > 0) {
            newFile.setExpireTime(LocalDateTime.now().plusDays(fileUploadVO.getExpireTime()));
        } else {
            // 默认7天过期
            newFile.setExpireTime(LocalDateTime.now().plusDays(7));
        }

        save(newFile);

        // 记录操作日志
        operationLogService.recordLog(deviceId, ipAddress, "UPLOAD", 
            fileName, 1, null, file.getSize(), null);

        return newFile;
    }

    @Override
    public void downloadFile(Long fileId, String downloadCode, String deviceId, String ipAddress, HttpServletResponse response) {
        File file = getById(fileId);
        if (file == null || file.getStatus() != 1) {
            throw new BusinessException("文件不存在或已失效");
        }

        // 检查文件是否过期
        if (file.getExpireTime() != null && LocalDateTime.now().isAfter(file.getExpireTime())) {
            throw new BusinessException("文件已过期");
        }

        // 检查下载密码
        if (file.getIsPublic() == 0) {
            if (!StringUtils.hasText(downloadCode) || !downloadCode.equals(file.getDownloadCode())) {
                throw new BusinessException("下载密码错误");
            }
        }

        // 检查文件是否存在
        java.io.File realFile = new java.io.File(storagePath + file.getStoragePath());
        if (!realFile.exists()) {
            throw new BusinessException("文件不存在");
        }

        // 设置响应头
        response.setContentType("application/octet-stream");
        response.setContentLengthLong(realFile.length());
        try {
            String encodedFileName = URLEncoder.encode(file.getFileName(), StandardCharsets.UTF_8.name());
            response.setHeader("Content-Disposition", "attachment; filename=\"" + encodedFileName + "\"");
        } catch (UnsupportedEncodingException e) {
            throw new BusinessException("文件名编码失败");
        }

        // 写入响应流
        long startTime = System.currentTimeMillis();
        try (InputStream inputStream = new FileInputStream(realFile);
             OutputStream outputStream = response.getOutputStream()) {
            
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            outputStream.flush();
        } catch (IOException e) {
            throw new BusinessException("文件下载失败");
        }

        // 更新下载次数
        file.setDownloadCount(file.getDownloadCount() + 1);
        updateById(file);

        // 记录操作日志
        long duration = System.currentTimeMillis() - startTime;
        operationLogService.recordLog(deviceId, ipAddress, "DOWNLOAD", 
            file.getFileName(), 1, null, file.getFileSize(), duration);
    }

    @Override
    public File getByFileHash(String fileHash) {
        LambdaQueryWrapper<File> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(File::getFileHash, fileHash);
        return getOne(queryWrapper);
    }

    @Override
    public List<File> getMyFiles(String deviceId) {
        LambdaQueryWrapper<File> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(File::getUploaderDeviceId, deviceId)
                   .eq(File::getStatus, 1)
                   .orderByDesc(File::getCreateTime);
        return list(queryWrapper);
    }

    @Override
    public boolean deleteFile(Long fileId, String deviceId) {
        File file = getById(fileId);
        if (file == null) {
            throw new BusinessException("文件不存在");
        }

        // 只能删除自己上传的文件
        if (!deviceId.equals(file.getUploaderDeviceId())) {
            throw new BusinessException("无权限删除该文件");
        }

        // 删除物理文件
        java.io.File realFile = new java.io.File(storagePath + file.getStoragePath());
        if (realFile.exists()) {
            realFile.delete();
        }

        // 逻辑删除数据库记录
        boolean success = removeById(fileId);

        if (success) {
            // 记录操作日志
            operationLogService.recordLog(deviceId, null, "DELETE_FILE", 
                file.getFileName(), 1, null, null, null);
        }

        return success;
    }

    @Override
    public List<File> getPublicFiles() {
        LambdaQueryWrapper<File> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(File::getIsPublic, 1)
                   .eq(File::getStatus, 1)
                   .gt(File::getExpireTime, LocalDateTime.now())
                   .orderByDesc(File::getCreateTime)
                   .last("limit 100");
        return list(queryWrapper);
    }

    @Override
    public boolean checkDownloadCode(Long fileId, String downloadCode) {
        File file = getById(fileId);
        if (file == null || file.getStatus() != 1) {
            throw new BusinessException("文件不存在或已失效");
        }
        
        if (file.getIsPublic() == 1) {
            return true;
        }
        
        return StringUtils.hasText(downloadCode) && downloadCode.equals(file.getDownloadCode());
    }

    /**
     * 检查文件类型是否允许
     */
    private boolean isFileTypeAllowed(String fileType) {
        if (!StringUtils.hasText(fileType)) {
            return false;
        }
        String[] types = allowedTypes.split(",");
        for (String type : types) {
            if (type.trim().equalsIgnoreCase(fileType)) {
                return true;
            }
        }
        return false;
    }
}
