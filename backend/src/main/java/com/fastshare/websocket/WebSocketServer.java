package com.fastshare.websocket;

import com.alibaba.fastjson2.JSON;
import com.fastshare.entity.Device;
import com.fastshare.service.DeviceService;
import com.fastshare.utils.JwtUtils;
import com.fastshare.vo.WebSocketMessage;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket服务端
 * 实现实时消息推送，包括传输进度、日志通知等
 */
@Slf4j
@Component
@ServerEndpoint("/ws")
public class WebSocketServer {

    /**
     * 保存所有连接的客户端会话
     * key: 设备ID, value: Session对象
     */
    private static final Map<String, Session> sessionMap = new ConcurrentHashMap<>();

    private static ApplicationContext applicationContext;

    private JwtUtils jwtUtils;
    private DeviceService deviceService;

    public static void setApplicationContext(ApplicationContext context) {
        applicationContext = context;
    }

    /**
     * 连接建立成功调用的方法
     */
    @OnOpen
    public void onOpen(Session session) {
        // 从查询参数获取token
        String queryString = session.getQueryString();
        if (queryString == null || !queryString.startsWith("token=")) {
            try {
                session.close(new CloseReason(CloseReason.CloseCodes.CANNOT_ACCEPT, "未授权"));
            } catch (IOException e) {
                log.error("关闭连接失败: {}", e.getMessage());
            }
            return;
        }

        String token = queryString.substring(6);
        try {
            // 初始化Bean
            if (jwtUtils == null) {
                jwtUtils = applicationContext.getBean(JwtUtils.class);
            }
            if (deviceService == null) {
                deviceService = applicationContext.getBean(DeviceService.class);
            }

            // 验证token
            String deviceId = jwtUtils.getDeviceIdFromToken(token);
            Device device = deviceService.getByDeviceId(deviceId);
            if (device == null || !jwtUtils.validateToken(token, deviceId)) {
                session.close(new CloseReason(CloseReason.CloseCodes.CANNOT_ACCEPT, "token无效"));
                return;
            }

            // 保存会话
            sessionMap.put(deviceId, session);
            log.info("设备 {} 连接WebSocket成功，当前在线设备数: {}", deviceId, sessionMap.size());

            // 发送欢迎消息
            sendMessage(deviceId, new WebSocketMessage("CONNECT_SUCCESS", "连接成功"));
        } catch (Exception e) {
            log.error("WebSocket连接验证失败: {}", e.getMessage());
            try {
                session.close(new CloseReason(CloseReason.CloseCodes.CANNOT_ACCEPT, "认证失败"));
            } catch (IOException ex) {
                log.error("关闭连接失败: {}", ex.getMessage());
            }
        }
    }

    /**
     * 连接关闭调用的方法
     */
    @OnClose
    public void onClose(Session session) {
        // 从map中移除
        sessionMap.entrySet().removeIf(entry -> entry.getValue().equals(session));
        log.info("WebSocket连接关闭，当前在线设备数: {}", sessionMap.size());
    }

    /**
     * 收到客户端消息后调用的方法
     */
    @OnMessage
    public void onMessage(String message, Session session) {
        log.info("收到客户端消息: {}", message);
    }

    /**
     * 发生错误时调用
     */
    @OnError
    public void onError(Session session, Throwable error) {
        log.error("WebSocket发生错误: {}", error.getMessage(), error);
    }

    /**
     * 向指定设备发送消息
     * @param deviceId 设备ID
     * @param message 消息内容
     */
    public static void sendMessage(String deviceId, WebSocketMessage message) {
        Session session = sessionMap.get(deviceId);
        if (session != null && session.isOpen()) {
            try {
                synchronized (session) {
                    session.getBasicRemote().sendText(JSON.toJSONString(message));
                }
            } catch (IOException e) {
                log.error("发送消息失败: {}", e.getMessage());
            }
        }
    }

    /**
     * 向所有在线设备广播消息
     * @param message 消息内容
     */
    public static void broadcastMessage(WebSocketMessage message) {
        String messageJson = JSON.toJSONString(message);
        for (Session session : sessionMap.values()) {
            if (session.isOpen()) {
                try {
                    synchronized (session) {
                        session.getBasicRemote().sendText(messageJson);
                    }
                } catch (IOException e) {
                    log.error("广播消息失败: {}", e.getMessage());
                }
            }
        }
    }

    /**
     * 检查设备是否在线
     * @param deviceId 设备ID
     * @return 是否在线
     */
    public static boolean isOnline(String deviceId) {
        Session session = sessionMap.get(deviceId);
        return session != null && session.isOpen();
    }
}
