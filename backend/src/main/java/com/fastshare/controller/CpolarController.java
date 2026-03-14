package com.fastshare.controller;

import com.fastshare.common.Result;
import com.fastshare.cpolar.CpolarService;
import org.springframework.web.bind.annotation.*;

/**
 * Cpolar控制器
 * 提供cpolar相关的API接口
 */
@RestController
@RequestMapping("/cpolar")
public class CpolarController {

    private final CpolarService cpolarService;

    public CpolarController(CpolarService cpolarService) {
        this.cpolarService = cpolarService;
    }

    /**
     * 获取当前公网地址
     */
    @GetMapping("/public-url")
    public Result<String> getPublicUrl() {
        String publicUrl = cpolarService.getCurrentPublicUrl();
        return Result.success(publicUrl);
    }

    /**
     * 检查cpolar是否正在运行
     */
    @GetMapping("/status")
    public Result<Boolean> getStatus() {
        boolean running = cpolarService.isRunning();
        return Result.success(running);
    }

    /**
     * 重启cpolar
     */
    @PostMapping("/restart")
    public Result<String> restart() {
        try {
            cpolarService.restart();
            return Result.success("重启成功", cpolarService.getCurrentPublicUrl());
        } catch (Exception e) {
            return Result.error("重启失败: " + e.getMessage());
        }
    }

    /**
     * 检查cpolar是否已安装
     */
    @GetMapping("/check-install")
    public Result<Boolean> checkInstall() {
        boolean installed = cpolarService.isCpolarInstalled();
        return Result.success(installed);
    }

    /**
     * 手动安装cpolar
     */
    @PostMapping("/install")
    public Result<Void> install() {
        try {
            if (cpolarService.isCpolarInstalled()) {
                return Result.success();
            }
            cpolarService.installCpolar();
            return Result.success();
        } catch (Exception e) {
            return Result.error("安装失败: " + e.getMessage());
        }
    }
}
