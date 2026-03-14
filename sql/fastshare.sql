-- 创建数据库
CREATE DATABASE IF NOT EXISTS fastshare DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE fastshare;

-- 1. 设备表：存储所有连接过的设备信息
CREATE TABLE IF NOT EXISTS `device` (
    `id` BIGINT NOT NULL COMMENT '主键ID',
    `device_id` VARCHAR(64) NOT NULL COMMENT '设备唯一标识',
    `device_name` VARCHAR(100) NOT NULL COMMENT '设备名称',
    `device_type` VARCHAR(20) NOT NULL COMMENT '设备类型：Windows/Mac/Android/iOS/Linux/Other',
    `os_version` VARCHAR(50) COMMENT '操作系统版本',
    `browser` VARCHAR(50) COMMENT '浏览器信息',
    `ip_address` VARCHAR(45) NOT NULL COMMENT 'IP地址',
    `location` VARCHAR(200) COMMENT '地理位置',
    `is_trusted` TINYINT DEFAULT 0 COMMENT '是否可信设备：0-否，1-是',
    `last_login_time` DATETIME COMMENT '最后登录时间',
    `last_active_time` DATETIME COMMENT '最后活跃时间',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_device_id` (`device_id`),
    KEY `idx_ip_address` (`ip_address`),
    KEY `idx_is_trusted` (`is_trusted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备表';

-- 2. 文件表：存储上传的文件信息
CREATE TABLE IF NOT EXISTS `file` (
    `id` BIGINT NOT NULL COMMENT '主键ID',
    `file_name` VARCHAR(255) NOT NULL COMMENT '文件名称',
    `file_size` BIGINT NOT NULL COMMENT '文件大小（字节）',
    `file_type` VARCHAR(50) COMMENT '文件类型',
    `file_hash` VARCHAR(64) NOT NULL COMMENT '文件MD5哈希值',
    `storage_path` VARCHAR(500) NOT NULL COMMENT '存储路径',
    `uploader_device_id` VARCHAR(64) NOT NULL COMMENT '上传者设备ID',
    `uploader_ip` VARCHAR(45) NOT NULL COMMENT '上传者IP',
    `download_count` INT DEFAULT 0 COMMENT '下载次数',
    `expire_time` DATETIME COMMENT '过期时间',
    `is_public` TINYINT DEFAULT 1 COMMENT '是否公开：0-私有，1-公开',
    `download_code` VARCHAR(10) COMMENT '下载密码',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-失效，1-正常',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_file_hash` (`file_hash`),
    KEY `idx_uploader_device` (`uploader_device_id`),
    KEY `idx_expire_time` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文件表';

-- 3. 操作日志表：存储所有操作记录
CREATE TABLE IF NOT EXISTS `operation_log` (
    `id` BIGINT NOT NULL COMMENT '主键ID',
    `device_id` VARCHAR(64) COMMENT '设备ID',
    `device_name` VARCHAR(100) COMMENT '设备名称',
    `ip_address` VARCHAR(45) NOT NULL COMMENT 'IP地址',
    `location` VARCHAR(200) COMMENT '地理位置',
    `operation_type` VARCHAR(20) NOT NULL COMMENT '操作类型：UPLOAD/DOWNLOAD/LOGIN/LOGOUT/DELETE_FILE/ADD_TRUSTED/REMOVE_TRUSTED',
    `target` VARCHAR(255) COMMENT '操作目标（文件名/设备ID等）',
    `status` TINYINT DEFAULT 1 COMMENT '操作状态：0-失败，1-成功',
    `error_msg` VARCHAR(500) COMMENT '错误信息',
    `file_size` BIGINT COMMENT '文件大小（字节）',
    `duration` BIGINT COMMENT '操作耗时（毫秒）',
    `user_agent` VARCHAR(500) COMMENT 'User Agent',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_operation_type` (`operation_type`),
    KEY `idx_device_id` (`device_id`),
    KEY `idx_ip_address` (`ip_address`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- 4. 传输记录表：存储文件传输记录
CREATE TABLE IF NOT EXISTS `transfer_record` (
    `id` BIGINT NOT NULL COMMENT '主键ID',
    `file_id` BIGINT NOT NULL COMMENT '文件ID',
    `file_name` VARCHAR(255) NOT NULL COMMENT '文件名称',
    `file_size` BIGINT NOT NULL COMMENT '文件大小',
    `sender_device_id` VARCHAR(64) NOT NULL COMMENT '发送方设备ID',
    `receiver_device_id` VARCHAR(64) COMMENT '接收方设备ID',
    `transfer_type` VARCHAR(20) NOT NULL COMMENT '传输类型：UPLOAD/DOWNLOAD/P2P',
    `transfer_status` VARCHAR(20) DEFAULT 'PROCESSING' COMMENT '传输状态：PENDING/PROCESSING/SUCCESS/FAILED/CANCELLED',
    `progress` INT DEFAULT 0 COMMENT '传输进度（0-100）',
    `speed` BIGINT DEFAULT 0 COMMENT '传输速度（字节/秒）',
    `start_time` DATETIME COMMENT '开始时间',
    `end_time` DATETIME COMMENT '结束时间',
    `error_msg` VARCHAR(500) COMMENT '错误信息',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_file_id` (`file_id`),
    KEY `idx_sender_device` (`sender_device_id`),
    KEY `idx_receiver_device` (`receiver_device_id`),
    KEY `idx_transfer_status` (`transfer_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='传输记录表';

-- 5. 系统配置表：存储系统配置信息
CREATE TABLE IF NOT EXISTS `system_config` (
    `id` BIGINT NOT NULL COMMENT '主键ID',
    `config_key` VARCHAR(100) NOT NULL COMMENT '配置键',
    `config_value` TEXT COMMENT '配置值',
    `config_desc` VARCHAR(200) COMMENT '配置描述',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- 插入初始配置数据
INSERT INTO `system_config` (`config_key`, `config_value`, `config_desc`) VALUES
('max_file_size', '10737418240', '最大文件大小（字节），默认10GB'),
('allowed_file_types', 'jpg,jpeg,png,gif,mp4,mp3,pdf,doc,docx,xls,xlsx,zip,rar,7z,tar,gz', '允许的文件类型'),
('file_expire_days', '7', '文件默认过期天数'),
('max_storage_size', '107374182400', '最大存储容量（字节），默认100GB'),
('enable_cpolar', 'true', '是否启用cpolar公网穿透'),
('cpolar_region', 'cn', 'cpolar区域'),
('enable_trusted_device', 'true', '是否启用可信设备验证'),
('login_fail_max_count', '5', '最大登录失败次数'),
('login_lock_time', '1800', '登录失败锁定时间（秒）'),
('log_keep_days', '30', '操作日志保留天数');
