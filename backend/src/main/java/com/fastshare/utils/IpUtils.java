package com.fastshare.utils;

import jakarta.servlet.http.HttpServletRequest;
import org.lionsoul.ip2region.xdb.Searcher;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * IP工具类
 * 用于获取客户端真实IP和IP地理位置解析
 */
@Component
public class IpUtils {

    private static Searcher searcher;

    static {
        try {
            // 加载ip2region数据库文件
            ClassPathResource resource = new ClassPathResource("ip2region.xdb");
            InputStream inputStream = resource.getInputStream();
            byte[] data = inputStream.readAllBytes();
            searcher = Searcher.newWithBuffer(data);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 获取客户端真实IP地址
     * @param request HTTP请求
     * @return IP地址
     */
    public String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (!StringUtils.hasText(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (!StringUtils.hasText(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (!StringUtils.hasText(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (!StringUtils.hasText(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (!StringUtils.hasText(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
            if ("127.0.0.1".equals(ip) || "0:0:0:0:0:0:0:1".equals(ip)) {
                // 获取本机真实IP
                try {
                    InetAddress inet = InetAddress.getLocalHost();
                    ip = inet.getHostAddress();
                } catch (UnknownHostException e) {
                    e.printStackTrace();
                }
            }
        }
        // 多个代理的情况，第一个IP为客户端真实IP
        if (ip != null && ip.length() > 15) {
            if (ip.indexOf(",") > 0) {
                ip = ip.substring(0, ip.indexOf(","));
            }
        }
        return ip;
    }

    /**
     * 根据IP地址获取地理位置
     * @param ip IP地址
     * @return 地理位置
     */
    public String getLocation(String ip) {
        if (!StringUtils.hasText(ip) || "127.0.0.1".equals(ip) || "0:0:0:0:0:0:0:1".equals(ip)) {
            return "本地网络";
        }
        try {
            String region = searcher.search(ip);
            // 格式：国家|区域|省份|城市|ISP
            String[] parts = region.split("\\|");
            StringBuilder location = new StringBuilder();
            for (String part : parts) {
                if (!"0".equals(part)) {
                    location.append(part).append(" ");
                }
            }
            return location.length() > 0 ? location.toString().trim() : "未知位置";
        } catch (Exception e) {
            return "未知位置";
        }
    }
}
