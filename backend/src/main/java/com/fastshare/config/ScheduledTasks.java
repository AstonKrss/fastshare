package com.fastshare.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fastshare.entity.File;
import com.fastshare.service.FileService;
import com.fastshare.service.OperationLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 定时任务配置类
 * 定期清理过期文件和日志
 */
@Slf4j
@Component
public class ScheduledTasks {

    private final FileService fileService;
    private final OperationLogService operationLogService;

    @Value("${fastshare.log.keep-days:30}")
    private Integer logKeepDays;

    public ScheduledTasks(FileService fileService, OperationLogService operationLogService) {
        this.fileService = fileService;
        this.operationLogService = operationLogService;
    }

    /**
     * 每天凌晨2点清理过期文件
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanExpiredFiles() {
        log.info("开始清理过期文件...");
        try {
            LambdaQueryWrapper<File> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.lt(File::getExpireTime, LocalDateTime.now())
                       .eq(File::getStatus, 1);
            
            List<File> expiredFiles = fileService.list(queryWrapper);
            for (File file : expiredFiles) {
                // 删除物理文件
                java.io.File realFile = new java.io.File(file.getStoragePath());
                if (realFile.exists()) {
                    realFile.delete();
                }
                // 标记为失效
                file.setStatus(0);
                fileService.updateById(file);
            }
            
            log.info("清理过期文件完成，共清理 {} 个文件", expiredFiles.size());
        } catch (Exception e) {
            log.error("清理过期文件失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 每周一凌晨3点清理过期日志
     */
    @Scheduled(cron = "0 0 3 * * MON")
    public void cleanExpiredLogs() {
        log.info("开始清理过期日志...");
        try {
            int count = operationLogService.cleanExpiredLogs(logKeepDays);
            log.info("清理过期日志完成，共清理 {} 条日志", count);
        } catch (Exception e) {
            log.error("清理过期日志失败: {}", e.getMessage(), e);
        }
    }
}
