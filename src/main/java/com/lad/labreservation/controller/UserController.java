package com.lad.labreservation.controller;

import com.lad.labreservation.dto.LoginDTO;
import com.lad.labreservation.entity.User;
import com.lad.labreservation.service.UserService;
import com.lad.labreservation.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@CrossOrigin
public class UserController {

    @Autowired
    private UserService userService;
    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody LoginDTO dto) {
        Map<String, Object> result = new HashMap<>();
        try {
            User user = userService.login(dto);
            String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
            result.put("success", true);
            result.put("token", token);
            result.put("username", user.getUsername());
            result.put("role", user.getRole());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
}
