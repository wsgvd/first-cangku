package com.lad.labreservation.service;

import com.lad.labreservation.entity.ChatMessage;

import java.util.List;

public interface ChatMessageService {
    List<ChatMessage> findConversation(Integer userId, Integer otherUserId);
    List<ChatMessage> findAll();
    ChatMessage send(Integer senderId, Integer receiverId, String content);
    int markConversationRead(Integer receiverId, Integer senderId);
    int unreadCount(Integer receiverId);
}