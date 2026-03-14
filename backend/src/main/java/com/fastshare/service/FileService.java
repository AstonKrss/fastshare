package com.fastshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fastshare.entity.File;
import com.fastshare.vo.FileUploadVO;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 文件服务接口
 */
public interface FileService extends IService<File> {

    /**
     * 上传文件
     * @param file 上传的文件
     * @param fileUploadVO 上传参数
     * @param deviceId 设备ID
     * @param ipAddress IP地址
     * @return 文件信息
     */
    File uploadFile(MultipartFile file, FileUploadVO fileUploadVO, String deviceId, String ipAddress);

    /**
     * 下载文件
     * @param fileId 文件ID
     * @param downloadCode 下载密码
     * @param deviceId 设备ID
     * @param ipAddress IP地址
     * @param response HTTP响应
     */
    void downloadFile(Long fileId, String downloadCode, String deviceId, String ipAddress, HttpServletResponse response);

    /**
     * 根据文件哈希查询文件（用于秒传）
     * @param fileHash 文件哈希
     * @return 文件信息
     */
    File getByFileHash(String fileHash);

    /**
     * 获取当前设备上传的文件列表
     * @param deviceId 设备ID
     * @return 文件列表
     */
    List<File> getMyFiles(String deviceId);

    /**
     * 删除文件
     * @param fileId 文件ID
     * @param deviceId 设备ID
     * @return 是否成功
     */
    boolean deleteFile(Long fileId, String deviceId);

    /**
     * 获取公开文件列表
     * @return 公开文件列表
     */
    List<File> getPublicFiles();

    /**
     * 检查下载密码是否正确
     * @param fileId 文件ID
     * @param downloadCode 下载密码
     * @return 是否正确
     */
    boolean checkDownloadCode(Long fileId, String downloadCode);
}
