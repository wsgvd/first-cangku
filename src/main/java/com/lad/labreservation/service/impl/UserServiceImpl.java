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
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public User login(LoginDTO dto) {
        if (dto == null || dto.getUsername() == null || dto.getPassword() == null) {
            throw new RuntimeException("账号和密码不能为空");
        }
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        User user = userMapper.selectOne(wrapper);
        if (user == null) throw new RuntimeException("用户不存在");
        boolean passwordMatches = user.getPassword().startsWith("$2")
            ? passwordEncoder.matches(dto.getPassword(), user.getPassword())
            : dto.getPassword().equals(user.getPassword());
        if (!passwordMatches)
            throw new RuntimeException("密码错误");
        if (user.getStatus() == 0) throw new RuntimeException("账号被禁用");
        return user;
    }

    @Override
    public boolean register(RegisterDTO dto) {
        if (dto == null || dto.getUsername() == null || dto.getPassword() == null) {
            throw new RuntimeException("账号和密码不能为空");
        }
        String username = dto.getUsername().trim();
        if (username.length() < 3 || username.length() > 50) {
            throw new RuntimeException("账号长度应为3到50个字符");
        }
        if (dto.getPassword().length() < 6) {
            throw new RuntimeException("密码长度不能少于6位");
        }
        if (findByUsername(username) != null) {
            throw new RuntimeException("账号已存在");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setPhone(dto.getPhone());
        user.setRole("USER");
        user.setStatus(1);
        return userMapper.insert(user) > 0;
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

    @Override
    public List<User> findAll() {
        return userMapper.selectList(null);
    }

    @Override
    public boolean updateProfile(Integer id, String nickname, String avatar) {
        if (id == null) throw new RuntimeException("用户ID不能为空");
        if (nickname == null || nickname.trim().isEmpty()) throw new RuntimeException("昵称不能为空");
        if (nickname.trim().length() > 50) throw new RuntimeException("昵称不能超过50个字符");
        if (avatar != null && avatar.length() > 500) throw new RuntimeException("头像地址过长");
        User update = new User();
        update.setId(id);
        update.setNickname(nickname.trim());
        update.setAvatar(avatar == null ? "" : avatar.trim());
        return userMapper.updateById(update) > 0;
    }
}
