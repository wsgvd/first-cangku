package com.lad.labreservation.service;

import com.lad.labreservation.entity.Notification;

import java.util.List;

public interface NotificationService {
    void send(Integer userId, String title, String content);
    List<Notification> findByUserId(Integer userId);
    boolean markRead(Integer id, Integer userId);
}