package com.fastshare.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

/**
 * 操作日志实体类
 * 记录所有用户操作，用于审计和安全监控
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("operation_log")
public class OperationLog extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 设备ID
     */
    private String deviceId;

    /**
     * 设备名称
     */
    private String deviceName;

    /**
     * IP地址
     */
    private String ipAddress;

    /**
     * 地理位置
     */
    private String location;

    /**
     * 操作类型
     * UPLOAD: 上传文件
     * DOWNLOAD: 下载文件
     * LOGIN: 登录
     * LOGOUT: 登出
     * DELETE_FILE: 删除文件
     * ADD_TRUSTED: 添加可信设备
     * REMOVE_TRUSTED: 移除可信设备
     */
    private String operationType;

    /**
     * 操作目标：文件名、设备ID等
     */
    private String target;

    /**
     * 操作状态：0-失败，1-成功
     */
    private Integer status;

    /**
     * 错误信息，操作失败时记录
     */
    private String errorMsg;

    /**
     * 文件大小（字节），文件操作时记录
     */
    private Long fileSize;

    /**
     * 操作耗时（毫秒）
     */
    private Long duration;

    /**
     * User Agent信息
     */
    private String userAgent;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
