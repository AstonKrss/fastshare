package com.fastshare.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

/**
 * 设备实体类
 * 存储所有连接过的设备信息，用于可信设备认证
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("device")
public class Device extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 设备唯一标识，由前端生成的UUID
     */
    private String deviceId;

    /**
     * 设备名称，用户可自定义
     */
    private String deviceName;

    /**
     * 设备类型：Windows/Mac/Android/iOS/Linux/Other
     */
    private String deviceType;

    /**
     * 操作系统版本
     */
    private String osVersion;

    /**
     * 浏览器信息
     */
    private String browser;

    /**
     * IP地址
     */
    private String ipAddress;

    /**
     * 地理位置，通过IP解析获得
     */
    private String location;

    /**
     * 是否可信设备：0-否，1-是
     * 可信设备无需验证即可访问
     */
    private Integer isTrusted;

    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;

    /**
     * 最后活跃时间
     */
    private LocalDateTime lastActiveTime;

    /**
     * 状态：0-禁用，1-正常
     */
    private Integer status;
}
