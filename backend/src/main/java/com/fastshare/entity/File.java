package com.fastshare.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

/**
 * 文件实体类
 * 存储上传文件的元数据信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("file")
public class File extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 文件类型（扩展名）
     */
    private String fileType;

    /**
     * 文件MD5哈希值，用于秒传和去重
     */
    private String fileHash;

    /**
     * 服务器存储路径
     */
    private String storagePath;

    /**
     * 上传者设备ID
     */
    private String uploaderDeviceId;

    /**
     * 上传者IP地址
     */
    private String uploaderIp;

    /**
     * 下载次数
     */
    private Integer downloadCount;

    /**
     * 文件过期时间
     */
    private LocalDateTime expireTime;

    /**
     * 是否公开：0-私有，1-公开
     */
    private Integer isPublic;

    /**
     * 下载密码，私有文件需要输入密码才能下载
     */
    private String downloadCode;

    /**
     * 状态：0-失效，1-正常
     */
    private Integer status;
}
