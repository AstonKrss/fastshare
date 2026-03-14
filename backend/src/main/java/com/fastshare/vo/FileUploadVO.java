package com.fastshare.vo;

import lombok.Data;

/**
 * 文件上传参数视图对象
 */
@Data
public class FileUploadVO {
    /**
     * 文件哈希值（MD5）
     */
    private String fileHash;

    /**
     * 是否公开：0-私有，1-公开
     */
    private Integer isPublic;

    /**
     * 下载密码（私有文件时使用）
     */
    private String downloadCode;

    /**
     * 过期时间（时间戳，毫秒）
     */
    private Long expireTime;
}
