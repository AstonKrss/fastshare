package com.fastshare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fastshare.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 操作日志Mapper接口
 */
@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {
}
