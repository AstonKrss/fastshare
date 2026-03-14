package com.fastshare.controller;

import com.fastshare.common.Result;
import com.fastshare.entity.Device;
import com.fastshare.entity.File;
import com.fastshare.service.FileService;
import com.fastshare.utils.IpUtils;
import com.fastshare.vo.FileUploadVO;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 文件控制器
 * 处理文件上传下载相关请求
 */
@RestController
@RequestMapping("/file")
public class FileController {

    private final FileService fileService;
    private final IpUtils ipUtils;

    public FileController(FileService fileService, IpUtils ipUtils) {
        this.fileService = fileService;
        this.ipUtils = ipUtils;
    }

    /**
     * 上传文件
     */
    @PostMapping("/upload")
    public Result<File> uploadFile(@RequestParam("file") MultipartFile file,
                                  FileUploadVO fileUploadVO,
                                  @RequestAttribute("device") Device device,
                                  HttpServletRequest request) {
        String ipAddress = ipUtils.getIpAddress(request);
        File savedFile = fileService.uploadFile(file, fileUploadVO, device.getDeviceId(), ipAddress);
        return Result.success("上传成功", savedFile);
    }

    /**
     * 下载文件
     */
    @GetMapping("/download/{fileId}")
    public void downloadFile(@PathVariable Long fileId,
                            @RequestParam(required = false) String downloadCode,
                            @RequestAttribute(value = "device", required = false) Device device,
                            HttpServletRequest request,
                            HttpServletResponse response) {
        String ipAddress = ipUtils.getIpAddress(request);
        String deviceId = device != null ? device.getDeviceId() : null;
        fileService.downloadFile(fileId, downloadCode, deviceId, ipAddress, response);
    }

    /**
     * 检查文件是否已存在（秒传校验）
     */
    @GetMapping("/check-hash/{fileHash}")
    public Result<Boolean> checkFileHash(@PathVariable String fileHash) {
        File file = fileService.getByFileHash(fileHash);
        return Result.success(file != null);
    }

    /**
     * 获取当前用户上传的文件列表
     */
    @GetMapping("/my")
    public Result<List<File>> getMyFiles(@RequestAttribute("device") Device device) {
        List<File> files = fileService.getMyFiles(device.getDeviceId());
        return Result.success(files);
    }

    /**
     * 获取公开文件列表
     */
    @GetMapping("/public")
    public Result<List<File>> getPublicFiles() {
        List<File> files = fileService.getPublicFiles();
        return Result.success(files);
    }

    /**
     * 删除文件
     */
    @DeleteMapping("/{fileId}")
    public Result<Void> deleteFile(@PathVariable Long fileId,
                                  @RequestAttribute("device") Device device) {
        boolean success = fileService.deleteFile(fileId, device.getDeviceId());
        return success ? Result.success() : Result.error("删除失败");
    }

    /**
     * 验证下载密码
     */
    @PostMapping("/verify-code/{fileId}")
    public Result<Boolean> verifyDownloadCode(@PathVariable Long fileId,
                                             @RequestParam String downloadCode) {
        boolean valid = fileService.checkDownloadCode(fileId, downloadCode);
        return Result.success(valid);
    }
}
