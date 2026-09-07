package com.lad.labreservation.controller;

import com.lad.labreservation.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    @Autowired
    private NotificationService notificationService;

    @GetMapping("/user/{userId}")
    public Map<String, Object> list(@PathVariable Integer userId) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", notificationService.findByUserId(userId));
        return result;
    }

    @PutMapping("/{id}/read")
    public Map<String, Object> markRead(@PathVariable Integer id, @RequestParam Integer userId) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", notificationService.markRead(id, userId));
        return result;
    }
}