package com.lad.labreservation.controller;

import com.lad.labreservation.dto.LoginDTO;
import com.lad.labreservation.dto.RegisterDTO;
import com.lad.labreservation.entity.User;
import com.lad.labreservation.service.UserService;
import com.lad.labreservation.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/user")
@CrossOrigin
public class UserController {

    @Autowired
    private UserService userService;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private com.lad.labreservation.service.OperationLogService operationLogService;

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody LoginDTO dto) {
        Map<String, Object> result = new HashMap<>();
        try {
            User user = userService.login(dto);
            String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
            result.put("success", true);
            result.put("token", token);
            result.put("userId", user.getId());
            result.put("username", user.getUsername());
            result.put("nickname", user.getNickname() == null ? user.getUsername() : user.getNickname());
            result.put("avatar", user.getAvatar());
            result.put("role", user.getRole());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody RegisterDTO dto) {
        Map<String, Object> result = new HashMap<>();
        try {
            userService.register(dto);
            result.put("success", true);
            result.put("message", "注册成功，请登录");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/list")
    public Map<String, Object> list() {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> users = userService.findAll().stream().map(user -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", user.getId());
            item.put("username", user.getUsername());
            item.put("phone", user.getPhone());
            item.put("role", user.getRole());
            item.put("status", user.getStatus());
            item.put("createTime", user.getCreateTime());
            return item;
        }).collect(java.util.stream.Collectors.toList());
        result.put("success", true);
        result.put("data", users);
        return result;
    }

    @GetMapping("/contacts")
    public Map<String, Object> contacts() {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> users = userService.findAll().stream().map(user -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", user.getId());
            item.put("username", user.getUsername());
            item.put("role", user.getRole());
            return item;
        }).collect(java.util.stream.Collectors.toList());
        result.put("success", true);
        result.put("data", users);
        return result;
    }

    @PutMapping("/{id}/status")
    public Map<String, Object> updateStatus(@PathVariable Integer id, @RequestParam Integer status) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", userService.updateStatus(id, status));
        if (Boolean.TRUE.equals(result.get("success"))) {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            operationLogService.record(username, "USER_STATUS", "USER", id, "status=" + status);
        }
        return result;
    }

    @GetMapping("/me")
    public Map<String, Object> me() {
        User user = currentUser();
        return profileResult(user);
    }

    @PutMapping("/me")
    public Map<String, Object> updateProfile(@RequestBody User profile) {
        Map<String, Object> result = new HashMap<>();
        try {
            User current = currentUser();
            result.put("success", userService.updateProfile(current.getId(), profile.getNickname(), profile.getAvatar()));
            result.put("data", profileResult(userService.findById(current.getId())).get("data"));
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    private User currentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userService.findByUsername(username);
        if (user == null) throw new RuntimeException("登录用户不存在");
        return user;
    }

    private Map<String, Object> profileResult(User user) {
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> data = new HashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname() == null ? user.getUsername() : user.getNickname());
        data.put("avatar", user.getAvatar());
        data.put("phone", user.getPhone());
        data.put("role", user.getRole());
        data.put("createTime", user.getCreateTime());
        result.put("success", true);
        result.put("data", data);
        return result;
    }
}
