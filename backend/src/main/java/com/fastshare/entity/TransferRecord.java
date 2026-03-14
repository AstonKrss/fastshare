package com.fastshare.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

/**
 * 传输记录实体类
 * 记录文件传输的详细过程，用于进度展示和历史查询
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("transfer_record")
public class TransferRecord extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 文件ID
     */
    private Long fileId;

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 发送方设备ID
     */
    private String senderDeviceId;

    /**
     * 接收方设备ID，P2P传输时使用
     */
    private String receiverDeviceId;

    /**
     * 传输类型：UPLOAD/DOWNLOAD/P2P
     */
    private String transferType;

    /**
     * 传输状态
     * PENDING: 等待中
     * PROCESSING: 传输中
     * SUCCESS: 传输成功
     * FAILED: 传输失败
     * CANCELLED: 已取消
     */
    private String transferStatus;

    /**
     * 传输进度（0-100）
     */
    private Integer progress;

    /**
     * 传输速度（字节/秒）
     */
    private Long speed;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 错误信息，传输失败时记录
     */
    private String errorMsg;
}
