package com.lad.labreservation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lad.labreservation.dto.LoginDTO;
import com.lad.labreservation.dto.RegisterDTO;
import com.lad.labreservation.entity.User;
import com.lad.labreservation.mapper.UserMapper;
import com.lad.labreservation.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public User login(LoginDTO dto) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        User user = userMapper.selectOne(wrapper);
        if (user == null) throw new RuntimeException("用户不存在");
        if (!dto.getPassword().equals(user.getPassword())) // 若数据库明文，直接用equals；若用BCrypt则改用matches
            throw new RuntimeException("密码错误");
        if (user.getStatus() == 0) throw new RuntimeException("账号被禁用");
        return user;
    }

    @Override
    public boolean register(RegisterDTO dto) {
        // 简单实现，略
        return true;
    }

    @Override
    public User findById(Integer id) { return userMapper.selectById(id); }

    @Override
    public User findByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        return userMapper.selectOne(wrapper);
    }
    @Override
    public boolean updateStatus(Integer userId, Integer status) {
        if (userId == null) {
            throw new RuntimeException("用户ID不能为空");
        }
        User user = new User();
        user.setId(userId);
        user.setStatus(status);  // 0禁用 1启用
        int result = userMapper.updateById(user);
        return result > 0;
    }
}
