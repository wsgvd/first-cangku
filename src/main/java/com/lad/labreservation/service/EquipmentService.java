package com.lad.labreservation.service;

import com.lad.labreservation.entity.Equipment;

import java.util.List;

public interface EquipmentService {

    // 查询所有可用设备（status = 1）
    List<Equipment> findAllAvailable();

    // 根据ID查询设备
    Equipment findById(Integer id);

    // 新增设备
    boolean addEquipment(Equipment equipment);

    // 更新设备
    boolean updateEquipment(Equipment equipment);

    // 删除设备（软删除，将status设为0）
    boolean deleteEquipment(Integer id);

    // 扣减设备数量（预约时调用）
    boolean deductQuantity(Integer id, Integer quantity);

    // 恢复设备数量（取消预约时调用）
    boolean restoreQuantity(Integer id, Integer quantity);
}