package com.bookkeeping.controller;

import com.bookkeeping.entity.User;
import com.bookkeeping.service.UserService;
import com.bookkeeping.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody User user) {
        Map<String, Object> result = new HashMap<>();
        User registered = userService.register(user);
        if (registered == null) {
            result.put("success", false);
            result.put("message", "用户名已存在");
        } else {
            result.put("success", true);
            result.put("message", "注册成功");
        }
        return result;
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody User user) {
        Map<String, Object> result = new HashMap<>();
        User loginUser = userService.login(user);
        if (loginUser == null) {
            result.put("success", false);
            result.put("message", "用户名或密码错误");
        } else {
            String role = loginUser.getRole() != null ? loginUser.getRole() : "user";
            String token = jwtUtil.generateToken(loginUser.getUsername(), role);
            result.put("success", true);
            result.put("message", "登录成功");
            result.put("token", token);
            result.put("role", role);
        }
        return result;
    }

    @PutMapping("/user/password")
    public Map<String, Object> changePassword(@RequestHeader("Authorization") String authHeader,
                                              @RequestBody Map<String, String> body) {
        Map<String, Object> result = new HashMap<>();
        String token = authHeader.replace("Bearer ", "");
        String username = jwtUtil.getUsernameFromToken(token);
        User user = userService.findByUsername(username);

        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");

        boolean success = userService.changePassword(user.getId(), oldPassword, newPassword);
        result.put("success", success);
        result.put("message", success ? "密码修改成功" : "旧密码错误");
        return result;
    }
}
