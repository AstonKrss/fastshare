package com.fastshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fastshare.entity.OperationLog;
import java.util.List;

/**
 * 操作日志服务接口
 */
public interface OperationLogService extends IService<OperationLog> {

    /**
     * 记录操作日志
     * @param deviceId 设备ID
     * @param ipAddress IP地址
     * @param operationType 操作类型
     * @param target 操作目标
     * @param status 操作状态
     * @param errorMsg 错误信息
     * @param fileSize 文件大小
     * @param duration 操作耗时
     */
    void recordLog(String deviceId, String ipAddress, String operationType, 
                  String target, Integer status, String errorMsg, 
                  Long fileSize, Long duration);

    /**
     * 获取最近的操作日志
     * @param limit 数量
     * @return 日志列表
     */
    List<OperationLog> getRecentLogs(Integer limit);

    /**
     * 获取指定设备的操作日志
     * @param deviceId 设备ID
     * @return 日志列表
     */
    List<OperationLog> getLogsByDeviceId(String deviceId);

    /**
     * 清理过期日志
     * @param days 保留天数
     * @return 清理数量
     */
    int cleanExpiredLogs(Integer days);
}
