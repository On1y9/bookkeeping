package com.bookkeeping.controller;

import com.bookkeeping.entity.User;
import com.bookkeeping.service.UserService;
import com.bookkeeping.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    // 检查是否是管理员
    private boolean isAdmin(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return "admin".equals(jwtUtil.getRoleFromToken(token));
    }

    @GetMapping("/users")
    public Map<String, Object> getUsers(@RequestHeader("Authorization") String authHeader) {
        Map<String, Object> result = new HashMap<>();
        if (!isAdmin(authHeader)) {
            result.put("success", false);
            result.put("message", "无权限");
            return result;
        }
        List<User> users = userService.findAll();
        result.put("success", true);
        result.put("list", users);
        return result;
    }

    @DeleteMapping("/users/{id}")
    public Map<String, Object> deleteUser(@RequestHeader("Authorization") String authHeader,
                                          @PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        if (!isAdmin(authHeader)) {
            result.put("success", false);
            result.put("message", "无权限");
            return result;
        }
        userService.delete(id);
        result.put("success", true);
        return result;
    }

    @PutMapping("/users/{id}/role")
    public Map<String, Object> toggleRole(@RequestHeader("Authorization") String authHeader,
                                          @PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        if (!isAdmin(authHeader)) {
            result.put("success", false);
            result.put("message", "无权限");
            return result;
        }
        userService.toggleRole(id);
        result.put("success", true);
        return result;
    }
}
