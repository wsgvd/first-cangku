package com.lad.labreservation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lad.labreservation.entity.OperationLog;
import com.lad.labreservation.mapper.OperationLogMapper;
import com.lad.labreservation.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OperationLogServiceImpl implements OperationLogService {
    @Autowired
    private OperationLogMapper operationLogMapper;

    @Override
    public void record(String username, String action, String targetType, Integer targetId, String details) {
        OperationLog log = new OperationLog();
        log.setUsername(username);
        log.setAction(action);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setDetails(details);
        log.setCreateTime(LocalDateTime.now());
        operationLogMapper.insert(log);
    }

    @Override
    public List<OperationLog> findRecent() {
        LambdaQueryWrapper<OperationLog> query = new LambdaQueryWrapper<>();
        query.orderByDesc(OperationLog::getCreateTime).last("LIMIT 100");
        return operationLogMapper.selectList(query);
    }
}