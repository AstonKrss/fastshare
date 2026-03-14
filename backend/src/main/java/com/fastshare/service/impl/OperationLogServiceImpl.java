package com.fastshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fastshare.entity.Device;
import com.fastshare.entity.OperationLog;
import com.fastshare.mapper.OperationLogMapper;
import com.fastshare.service.DeviceService;
import com.fastshare.service.OperationLogService;
import com.fastshare.utils.IpUtils;
import com.fastshare.vo.WebSocketMessage;
import com.fastshare.websocket.WebSocketServer;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 操作日志服务实现类
 */
@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog> implements OperationLogService {

    private final DeviceService deviceService;
    private final IpUtils ipUtils;

    public OperationLogServiceImpl(DeviceService deviceService, IpUtils ipUtils) {
        this.deviceService = deviceService;
        this.ipUtils = ipUtils;
    }

    @Async
    @Override
    public void recordLog(String deviceId, String ipAddress, String operationType, 
                         String target, Integer status, String errorMsg, 
                         Long fileSize, Long duration) {
        OperationLog log = new OperationLog();
        log.setDeviceId(deviceId);
        
        // 获取设备名称
        if (deviceId != null) {
            Device device = deviceService.getByDeviceId(deviceId);
            if (device != null) {
                log.setDeviceName(device.getDeviceName());
            }
        }
        
        log.setIpAddress(ipAddress);
        log.setLocation(ipUtils.getLocation(ipAddress));
        log.setOperationType(operationType);
        log.setTarget(target);
        log.setStatus(status);
        log.setErrorMsg(errorMsg);
        log.setFileSize(fileSize);
        log.setDuration(duration);
        log.setCreateTime(LocalDateTime.now());
        
        save(log);
        
        // 实时推送日志到前端
        WebSocketServer.broadcastMessage(new WebSocketMessage<>("OPERATION_LOG", log));
    }

    @Override
    public List<OperationLog> getRecentLogs(Integer limit) {
        LambdaQueryWrapper<OperationLog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(OperationLog::getCreateTime)
                   .last("limit " + limit);
        return list(queryWrapper);
    }

    @Override
    public List<OperationLog> getLogsByDeviceId(String deviceId) {
        LambdaQueryWrapper<OperationLog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OperationLog::getDeviceId, deviceId)
                   .orderByDesc(OperationLog::getCreateTime)
                   .last("limit 100");
        return list(queryWrapper);
    }

    @Override
    public int cleanExpiredLogs(Integer days) {
        LambdaQueryWrapper<OperationLog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.lt(OperationLog::getCreateTime, LocalDateTime.now().minusDays(days));
        return baseMapper.delete(queryWrapper);
    }
}
