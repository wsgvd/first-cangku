package com.lad.labreservation.controller;

import com.lad.labreservation.entity.ChatMessage;
import com.lad.labreservation.service.ChatMessageService;
import com.lad.labreservation.service.UserService;
import com.lad.labreservation.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    @Autowired
    private ChatMessageService chatMessageService;
    @Autowired
    private UserService userService;

    @GetMapping("/conversation")
    public Map<String, Object> conversation(@RequestParam(defaultValue = "1") Integer otherUserId) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = currentUserId();
        chatMessageService.markConversationRead(userId, otherUserId);
        result.put("success", true);
        result.put("data", chatMessageService.findConversation(userId, otherUserId));
        return result;
    }

    @GetMapping("/all")
    public Map<String, Object> all() {
        Map<String, Object> result = new HashMap<>();
        List<ChatMessage> messages = chatMessageService.findAll();
        result.put("success", true);
        result.put("data", messages);
        return result;
    }

    @PostMapping("/send")
    public Map<String, Object> send(@RequestBody ChatMessage message) {
        Map<String, Object> result = new HashMap<>();
        try {
            Integer senderId = currentUserId();
            result.put("success", true);
            result.put("data", chatMessageService.send(senderId, message.getReceiverId(), message.getContent()));
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/unread-count")
    public Map<String, Object> unreadCount() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", chatMessageService.unreadCount(currentUserId()));
        return result;
    }

    private Integer currentUserId() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userService.findByUsername(username);
        if (user == null) throw new RuntimeException("登录用户不存在");
        return user.getId();
    }
}