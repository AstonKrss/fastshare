package com.fastshare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fastshare.entity.Device;
import org.apache.ibatis.annotations.Mapper;

/**
 * 设备Mapper接口
 * 继承BaseMapper获得基础CRUD功能
 */
@Mapper
public interface DeviceMapper extends BaseMapper<Device> {
}
