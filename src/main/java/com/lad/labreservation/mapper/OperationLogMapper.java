package com.lad.labreservation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lad.labreservation.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {
}