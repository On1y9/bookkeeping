package com.bookkeeping.controller;

import com.bookkeeping.entity.Budget;
import com.bookkeeping.entity.User;
import com.bookkeeping.service.BudgetService;
import com.bookkeeping.service.UserService;
import com.bookkeeping.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class BudgetController {

    @Autowired
    private BudgetService budgetService;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/budget")
    public Map<String, Object> getBudget(@RequestHeader("Authorization") String authHeader,
                                         @RequestParam String month) {
        Map<String, Object> result = new HashMap<>();
        String token = authHeader.replace("Bearer ", "");
        String username = jwtUtil.getUsernameFromToken(token);
        User user = userService.findByUsername(username);

        Budget budget = budgetService.getBudget(user.getId(), month);
        result.put("success", true);
        result.put("amount", budget != null ? budget.getAmount() : 0);
        return result;
    }

    @PutMapping("/budget")
    public Map<String, Object> saveBudget(@RequestHeader("Authorization") String authHeader,
                                          @RequestBody Map<String, Object> body) {
        Map<String, Object> result = new HashMap<>();
        String token = authHeader.replace("Bearer ", "");
        String username = jwtUtil.getUsernameFromToken(token);
        User user = userService.findByUsername(username);

        String month = (String) body.get("month");
        Double amount = Double.valueOf(body.get("amount").toString());
        budgetService.saveBudget(user.getId(), month, amount);

        result.put("success", true);
        result.put("message", "预算设置成功");
        return result;
    }
}
