package com.bookkeeping.service;

import com.bookkeeping.entity.User;
import com.bookkeeping.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    public User register(User user) {
        User exist = userMapper.findByUsername(user.getUsername());
        if (exist != null) {
            return null;
        }
        // MD5 加密密码（简单方式，适合学习）
        user.setPassword(DigestUtils.md5DigestAsHex(user.getPassword().getBytes(StandardCharsets.UTF_8)));
        userMapper.insert(user);
        return user;
    }

    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    public User login(User user) {
        User exist = userMapper.findByUsername(user.getUsername());
        if (exist == null) {
            return null;
        }
        String encrypted = DigestUtils.md5DigestAsHex(user.getPassword().getBytes(StandardCharsets.UTF_8));
        if (!encrypted.equals(exist.getPassword())) {
            return null;
        }
        return exist;
    }

    public List<User> findAll() {
        return userMapper.findAll();
    }

    public boolean changePassword(Integer userId, String oldPassword, String newPassword) {
        User user = userMapper.findById(userId);
        String oldEncrypted = DigestUtils.md5DigestAsHex(oldPassword.getBytes(StandardCharsets.UTF_8));
        if (!oldEncrypted.equals(user.getPassword())) {
            return false;  // 旧密码不对
        }
        user.setPassword(DigestUtils.md5DigestAsHex(newPassword.getBytes(StandardCharsets.UTF_8)));
        userMapper.updatePassword(user);
        return true;
    }

    public int delete(Integer id) {
        return userMapper.delete(id);
    }

    public int toggleRole(Integer id) {
        return userMapper.toggleRole(id);
    }
}
