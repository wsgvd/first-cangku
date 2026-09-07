package com.lad.labreservation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.lad.labreservation.entity.ChatMessage;
import com.lad.labreservation.mapper.ChatMessageMapper;
import com.lad.labreservation.service.ChatMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatMessageServiceImpl implements ChatMessageService {
    @Autowired
    private ChatMessageMapper chatMessageMapper;

    @Override
    public List<ChatMessage> findConversation(Integer userId, Integer otherUserId) {
        LambdaQueryWrapper<ChatMessage> query = new LambdaQueryWrapper<>();
        query.and(wrapper -> wrapper
                .and(first -> first.eq(ChatMessage::getSenderId, userId).eq(ChatMessage::getReceiverId, otherUserId))
                .or(second -> second.eq(ChatMessage::getSenderId, otherUserId).eq(ChatMessage::getReceiverId, userId)))
                .orderByAsc(ChatMessage::getCreateTime);
        return chatMessageMapper.selectList(query);
    }

    @Override
    public List<ChatMessage> findAll() {
        LambdaQueryWrapper<ChatMessage> query = new LambdaQueryWrapper<>();
        query.orderByAsc(ChatMessage::getCreateTime);
        return chatMessageMapper.selectList(query);
    }

    @Override
    public ChatMessage send(Integer senderId, Integer receiverId, String content) {
        if (senderId == null || receiverId == null || content == null || content.trim().isEmpty()) {
            throw new RuntimeException("消息内容不能为空");
        }
        if (content.length() > 1000) throw new RuntimeException("消息不能超过1000个字符");
        ChatMessage message = new ChatMessage();
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setContent(content.trim());
        message.setReadStatus(0);
        message.setCreateTime(LocalDateTime.now());
        chatMessageMapper.insert(message);
        return message;
    }

    @Override
    public int markConversationRead(Integer receiverId, Integer senderId) {
        LambdaUpdateWrapper<ChatMessage> update = new LambdaUpdateWrapper<>();
        update.eq(ChatMessage::getReceiverId, receiverId)
                .eq(ChatMessage::getSenderId, senderId)
                .eq(ChatMessage::getReadStatus, 0)
                .set(ChatMessage::getReadStatus, 1);
        return chatMessageMapper.update(null, update);
    }

    @Override
    public int unreadCount(Integer receiverId) {
        LambdaQueryWrapper<ChatMessage> query = new LambdaQueryWrapper<>();
        query.eq(ChatMessage::getReceiverId, receiverId)
                .eq(ChatMessage::getReadStatus, 0);
        return Math.toIntExact(chatMessageMapper.selectCount(query));
    }
}