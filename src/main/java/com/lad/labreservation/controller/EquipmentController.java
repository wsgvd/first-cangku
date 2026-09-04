package com.lad.labreservation.controller;

import com.lad.labreservation.entity.Equipment;
import com.lad.labreservation.service.EquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/equipment")
@CrossOrigin
public class EquipmentController {

    @Autowired
    private EquipmentService equipmentService;

    @GetMapping("/list")
    public Map<String, Object> list() {
        Map<String, Object> result = new HashMap<>();
        List<Equipment> list = equipmentService.findAllAvailable();
        result.put("success", true);
        result.put("data", list);
        return result;
    }

    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        Equipment e = equipmentService.findById(id);
        if (e != null) {
            result.put("success", true);
            result.put("data", e);
        } else {
            result.put("success", false);
            result.put("message", "设备不存在");
        }
        return result;
    }

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Equipment equipment) {
        Map<String, Object> result = new HashMap<>();
        boolean success = equipmentService.addEquipment(equipment);
        result.put("success", success);
        return result;
    }

    @PutMapping("/update")
    public Map<String, Object> update(@RequestBody Equipment equipment) {
        Map<String, Object> result = new HashMap<>();
        boolean success = equipmentService.updateEquipment(equipment);
        result.put("success", success);
        return result;
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        boolean success = equipmentService.deleteEquipment(id);
        result.put("success", success);
        return result;
    }
}
