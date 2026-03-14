package com.fastshare.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * WebSocket消息对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WebSocketMessage<T> {
    /**
     * 消息类型
     * CONNECT_SUCCESS: 连接成功
     * TRANSFER_PROGRESS: 传输进度
     * NEW_FILE: 新文件上传
     * NEW_DEVICE: 新设备连接
     * OPERATION_LOG: 操作日志
     * SYSTEM_NOTICE: 系统通知
     */
    private String type;

    /**
     * 消息内容
     */
    private T data;
}
