package com.fastshare.controller;

import com.fastshare.common.Result;
import com.fastshare.entity.OperationLog;
import com.fastshare.service.OperationLogService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 日志控制器
 * 提供操作日志相关的API接口
 */
@RestController
@RequestMapping("/log")
public class LogController {

    private final OperationLogService operationLogService;

    public LogController(OperationLogService operationLogService) {
        this.operationLogService = operationLogService;
    }

    /**
     * 获取最近的操作日志
     */
    @GetMapping("/recent")
    public Result<List<OperationLog>> getRecentLogs(@RequestParam(defaultValue = "50") Integer limit) {
        List<OperationLog> logs = operationLogService.getRecentLogs(limit);
        return Result.success(logs);
    }

    /**
     * 获取当前设备的操作日志
     */
    @GetMapping("/my")
    public Result<List<OperationLog>> getMyLogs(@RequestAttribute("device") Device device) {
        List<OperationLog> logs = operationLogService.getLogsByDeviceId(device.getDeviceId());
        return Result.success(logs);
    }

    /**
     * 清理过期日志
     */
    @DeleteMapping("/clean")
    public Result<Integer> cleanExpiredLogs(@RequestParam(defaultValue = "30") Integer days) {
        int count = operationLogService.cleanExpiredLogs(days);
        return Result.success("清理成功，共清理 " + count + " 条日志", count);
    }
}
