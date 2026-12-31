package com.lad.labreservation.controller;

import com.lad.labreservation.entity.EquipmentComment;
import com.lad.labreservation.entity.User;
import com.lad.labreservation.service.CommentService;
import com.lad.labreservation.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;

@RestController
@RequestMapping("/api/comments")
public class CommentController {
    @Autowired
    private CommentService commentService;
    @Autowired
    private UserService userService;

    @GetMapping("/equipment/{equipmentId}")
    public Map<String, Object> list(@PathVariable Integer equipmentId) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> comments = new ArrayList<>();
        for (EquipmentComment comment : commentService.findByEquipment(equipmentId)) {
            Map<String, Object> item = new HashMap<>();
            User user = userService.findById(comment.getUserId());
            item.put("id", comment.getId());
            item.put("equipmentId", comment.getEquipmentId());
            item.put("userId", comment.getUserId());
            item.put("username", user != null ? user.getUsername() : "用户 #" + comment.getUserId());
            item.put("avatar", user != null ? user.getAvatar() : "");
            item.put("parentId", comment.getParentId());
            item.put("content", comment.getContent());
            item.put("likeCount", comment.getLikeCount());
            item.put("dislikeCount", comment.getDislikeCount());
            item.put("createTime", comment.getCreateTime());
            comments.add(item);
        }
        result.put("success", true);
        result.put("data", comments);
        return result;
    }

    @PostMapping
    public Map<String, Object> add(@RequestBody EquipmentComment comment) {
        Map<String, Object> result = new HashMap<>();
        try {
            result.put("success", true);
            result.put("data", commentService.add(comment.getEquipmentId(), currentUserId(), comment.getParentId(), comment.getContent()));
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/{id}/vote")
    public Map<String, Object> vote(@PathVariable Integer id, @RequestParam String type) {
        Map<String, Object> result = new HashMap<>();
        try {
            result.put("success", commentService.vote(id, currentUserId(), type));
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    private Integer currentUserId() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userService.findByUsername(username);
        if (user == null) throw new RuntimeException("登录用户不存在");
        return user.getId();
    }
}