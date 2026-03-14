package com.fastshare.controller;

import com.fastshare.common.Result;
import com.fastshare.entity.Device;
import com.fastshare.service.DeviceService;
import com.fastshare.utils.IpUtils;
import com.fastshare.vo.DeviceVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 设备控制器
 * 处理设备相关的HTTP请求
 */
@RestController
@RequestMapping("/device")
public class DeviceController {

    private final DeviceService deviceService;
    private final IpUtils ipUtils;

    public DeviceController(DeviceService deviceService, IpUtils ipUtils) {
        this.deviceService = deviceService;
        this.ipUtils = ipUtils;
    }

    /**
     * 设备注册接口
     * 新设备首次访问时调用，返回JWT令牌
     */
    @PostMapping("/register")
    public Result<String> register(@Valid @RequestBody DeviceVO deviceVO, HttpServletRequest request) {
        String ipAddress = ipUtils.getIpAddress(request);
        String userAgent = request.getHeader("User-Agent");
        String token = deviceService.registerDevice(deviceVO, ipAddress, userAgent);
        return Result.success("注册成功", token);
    }

    /**
     * 获取当前设备信息
     */
    @GetMapping("/info")
    public Result<Device> getCurrentDevice(@RequestAttribute("device") Device device) {
        return Result.success(device);
    }

    /**
     * 获取所有设备列表
     */
    @GetMapping("/list")
    public Result<List<Device>> getAllDevices() {
        List<Device> devices = deviceService.getAllDevices();
        return Result.success(devices);
    }

    /**
     * 获取可信设备列表
     */
    @GetMapping("/trusted")
    public Result<List<Device>> getTrustedDevices() {
        List<Device> devices = deviceService.getTrustedDevices();
        return Result.success(devices);
    }

    /**
     * 添加可信设备
     */
    @PostMapping("/trusted/{deviceId}")
    public Result<Void> addTrustedDevice(@PathVariable String deviceId) {
        boolean success = deviceService.addTrustedDevice(deviceId);
        return success ? Result.success() : Result.error("添加失败");
    }

    /**
     * 移除可信设备
     */
    @DeleteMapping("/trusted/{deviceId}")
    public Result<Void> removeTrustedDevice(@PathVariable String deviceId) {
        boolean success = deviceService.removeTrustedDevice(deviceId);
        return success ? Result.success() : Result.error("移除失败");
    }

    /**
     * 检查当前设备是否可信
     */
    @GetMapping("/is-trusted")
    public Result<Boolean> isTrusted(@RequestAttribute("device") Device device) {
        boolean isTrusted = device.getIsTrusted() == 1;
        return Result.success(isTrusted);
    }
}
