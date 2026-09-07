package com.lad.labreservation.service;

import com.lad.labreservation.dto.LoginDTO;
import com.lad.labreservation.dto.RegisterDTO;
import com.lad.labreservation.entity.User;
import java.util.List;

public interface UserService {

    // 登录
    User login(LoginDTO loginDTO);

    // 注册
    boolean register(RegisterDTO registerDTO);

    // 根据ID查询用户
    User findById(Integer id);

    // 根据用户名查询用户
    User findByUsername(String username);

    // 更新用户状态（禁用/启用）
    boolean updateStatus(Integer id, Integer status);

    List<User> findAll();

    boolean updateProfile(Integer id, String nickname, String avatar);
}
