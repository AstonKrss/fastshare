package com.fastshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fastshare.entity.Device;
import com.fastshare.vo.DeviceVO;

import java.util.List;

/**
 * 设备服务接口
 */
public interface DeviceService extends IService<Device> {

    /**
     * 根据设备ID查询设备
     * @param deviceId 设备ID
     * @return 设备信息
     */
    Device getByDeviceId(String deviceId);

    /**
     * 注册新设备
     * @param deviceVO 设备信息
     * @param ipAddress IP地址
     * @param userAgent User Agent
     * @return JWT令牌
     */
    String registerDevice(DeviceVO deviceVO, String ipAddress, String userAgent);

    /**
     * 更新设备最后活跃时间
     * @param deviceId 设备ID
     */
    void updateLastActiveTime(String deviceId);

    /**
     * 添加可信设备
     * @param deviceId 设备ID
     * @return 是否成功
     */
    boolean addTrustedDevice(String deviceId);

    /**
     * 移除可信设备
     * @param deviceId 设备ID
     * @return 是否成功
     */
    boolean removeTrustedDevice(String deviceId);

    /**
     * 获取可信设备列表
     * @return 可信设备列表
     */
    List<Device> getTrustedDevices();

    /**
     * 获取所有设备列表
     * @return 设备列表
     */
    List<Device> getAllDevices();

    /**
     * 验证设备是否可信
     * @param deviceId 设备ID
     * @return 是否可信
     */
    boolean isTrustedDevice(String deviceId);
}
