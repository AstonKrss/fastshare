package com.fastshare.security;

import com.fastshare.entity.Device;
import com.fastshare.service.DeviceService;
import com.fastshare.utils.JwtUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.Collections;

/**
 * 设备认证过滤器
 * 每个请求都会经过该过滤器，校验请求头中的token，获取设备信息
 */
@Component
public class DeviceAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final DeviceService deviceService;

    public DeviceAuthenticationFilter(JwtUtils jwtUtils, DeviceService deviceService) {
        this.jwtUtils = jwtUtils;
        this.deviceService = deviceService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                   FilterChain filterChain) throws ServletException, IOException {
        // 从请求头获取token
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            try {
                // 解析token获取设备ID
                String deviceId = jwtUtils.getDeviceIdFromToken(token);
                if (deviceId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    // 查询设备信息
                    Device device = deviceService.getByDeviceId(deviceId);
                    if (device != null && device.getStatus() == 1 && jwtUtils.validateToken(token, deviceId)) {
                        // 认证通过，设置到Security上下文
                        UsernamePasswordAuthenticationToken authentication = 
                            new UsernamePasswordAuthenticationToken(device, null, Collections.emptyList());
                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                        
                        // 更新设备最后活跃时间
                        deviceService.updateLastActiveTime(deviceId);
                    }
                }
            } catch (Exception e) {
                logger.error("认证失败: {}", e);
            }
        }
        
        filterChain.doFilter(request, response);
    }
}
