package com.lad.labreservation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lad.labreservation.entity.Equipment;
import com.lad.labreservation.mapper.EquipmentMapper;
import com.lad.labreservation.service.EquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EquipmentServiceImpl implements EquipmentService {

    @Autowired
    private EquipmentMapper equipmentMapper;

    @Override
    public List<Equipment> findAllAvailable() {
        LambdaQueryWrapper<Equipment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Equipment::getStatus, 1);
        return equipmentMapper.selectList(wrapper);
    }

    @Override
    public Equipment findById(Integer id) {
        return equipmentMapper.selectById(id);
    }

    @Override
    public boolean addEquipment(Equipment equipment) {
        equipment.setCreateTime(java.time.LocalDateTime.now());
        equipment.setStatus(1);
        return equipmentMapper.insert(equipment) > 0;
    }

    @Override
    public boolean updateEquipment(Equipment equipment) {
        return equipmentMapper.updateById(equipment) > 0;
    }

    @Override
    public boolean deleteEquipment(Integer id) {
        Equipment e = new Equipment();
        e.setId(id);
        e.setStatus(0);
        return equipmentMapper.updateById(e) > 0;
    }
    @Override
    public boolean restoreQuantity(Integer equipmentId, Integer quantity) {
        // 1. 查询设备是否存在
        Equipment equipment = equipmentMapper.selectById(equipmentId);
        if (equipment == null) {
            throw new RuntimeException("设备不存在");
        }

        // 2. 归还数量（库存增加）
        equipment.setTotalQuantity(equipment.getTotalQuantity() + quantity);
        int result = equipmentMapper.updateById(equipment);
        return result > 0;
    }
    @Override
    @Transactional
    public boolean deductQuantity(Integer equipmentId, Integer quantity) {
        // 使用 UpdateWrapper 实现原子扣减
        com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<Equipment> wrapper =
                new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<>();
        wrapper.eq("id", equipmentId)
                .ge("total_quantity", quantity)   // 确保足够
                .setSql("total_quantity = total_quantity - " + quantity);
        int rows = equipmentMapper.update(null, wrapper);
        return rows > 0;
    }
}
