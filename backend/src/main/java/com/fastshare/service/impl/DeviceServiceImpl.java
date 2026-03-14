package com.fastshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fastshare.entity.Device;
import com.fastshare.mapper.DeviceMapper;
import com.fastshare.service.DeviceService;
import com.fastshare.utils.IpUtils;
import com.fastshare.utils.JwtUtils;
import com.fastshare.vo.DeviceVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 设备服务实现类
 */
@Service
public class DeviceServiceImpl extends ServiceImpl<DeviceMapper, Device> implements DeviceService {

    private final JwtUtils jwtUtils;
    private final IpUtils ipUtils;

    public DeviceServiceImpl(JwtUtils jwtUtils, IpUtils ipUtils) {
        this.jwtUtils = jwtUtils;
        this.ipUtils = ipUtils;
    }

    @Override
    public Device getByDeviceId(String deviceId) {
        LambdaQueryWrapper<Device> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Device::getDeviceId, deviceId);
        return getOne(queryWrapper);
    }

    @Override
    public String registerDevice(DeviceVO deviceVO, String ipAddress, String userAgent) {
        // 检查设备是否已存在
        Device existDevice = getByDeviceId(deviceVO.getDeviceId());
        if (existDevice != null) {
            // 更新设备信息
            existDevice.setLastLoginTime(LocalDateTime.now());
            existDevice.setLastActiveTime(LocalDateTime.now());
            existDevice.setIpAddress(ipAddress);
            existDevice.setLocation(ipUtils.getLocation(ipAddress));
            updateById(existDevice);
            // 生成新的token
            return jwtUtils.generateToken(deviceVO.getDeviceId());
        }

        // 注册新设备
        Device device = new Device();
        BeanUtils.copyProperties(deviceVO, device);
        device.setIpAddress(ipAddress);
        device.setLocation(ipUtils.getLocation(ipAddress));
        device.setIsTrusted(0); // 默认不可信
        device.setStatus(1); // 默认正常
        device.setLastLoginTime(LocalDateTime.now());
        device.setLastActiveTime(LocalDateTime.now());
        save(device);

        // 生成JWT令牌
        return jwtUtils.generateToken(deviceVO.getDeviceId());
    }

    @Override
    public void updateLastActiveTime(String deviceId) {
        Device device = getByDeviceId(deviceId);
        if (device != null) {
            device.setLastActiveTime(LocalDateTime.now());
            updateById(device);
        }
    }

    @Override
    public boolean addTrustedDevice(String deviceId) {
        Device device = getByDeviceId(deviceId);
        if (device != null) {
            device.setIsTrusted(1);
            return updateById(device);
        }
        return false;
    }

    @Override
    public boolean removeTrustedDevice(String deviceId) {
        Device device = getByDeviceId(deviceId);
        if (device != null) {
            device.setIsTrusted(0);
            return updateById(device);
        }
        return false;
    }

    @Override
    public List<Device> getTrustedDevices() {
        LambdaQueryWrapper<Device> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Device::getIsTrusted, 1)
                   .orderByDesc(Device::getLastActiveTime);
        return list(queryWrapper);
    }

    @Override
    public List<Device> getAllDevices() {
        LambdaQueryWrapper<Device> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Device::getLastActiveTime);
        return list(queryWrapper);
    }

    @Override
    public boolean isTrustedDevice(String deviceId) {
        Device device = getByDeviceId(deviceId);
        return device != null && device.getIsTrusted() == 1;
    }
}
