package com.fastshare.vo;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

/**
 * 设备视图对象
 * 用于接收前端传递的设备信息
 */
@Data
public class DeviceVO {
    /**
     * 设备唯一标识
     */
    @NotBlank(message = "设备ID不能为空")
    private String deviceId;

    /**
     * 设备名称
     */
    private String deviceName;

    /**
     * 设备类型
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
}
