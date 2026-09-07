package com.lad.labreservation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lad.labreservation.entity.Notification;
import com.lad.labreservation.mapper.NotificationMapper;
import com.lad.labreservation.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {
    @Autowired
    private NotificationMapper notificationMapper;

    @Override
    public void send(Integer userId, String title, String content) {
        if (userId == null) return;
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setReadStatus(0);
        notification.setCreateTime(LocalDateTime.now());
        notificationMapper.insert(notification);
    }

    @Override
    public List<Notification> findByUserId(Integer userId) {
        LambdaQueryWrapper<Notification> query = new LambdaQueryWrapper<>();
        query.eq(Notification::getUserId, userId)
                .orderByDesc(Notification::getCreateTime);
        return notificationMapper.selectList(query);
    }

    @Override
    public boolean markRead(Integer id, Integer userId) {
        LambdaQueryWrapper<Notification> query = new LambdaQueryWrapper<>();
        query.eq(Notification::getId, id).eq(Notification::getUserId, userId);
        Notification notification = notificationMapper.selectOne(query);
        if (notification == null) return false;
        Notification update = new Notification();
        update.setId(id);
        update.setReadStatus(1);
        return notificationMapper.updateById(update) > 0;
    }
}