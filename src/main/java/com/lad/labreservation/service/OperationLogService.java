package com.lad.labreservation.service;

import com.lad.labreservation.entity.OperationLog;

import java.util.List;

public interface OperationLogService {
    void record(String username, String action, String targetType, Integer targetId, String details);
    List<OperationLog> findRecent();
}