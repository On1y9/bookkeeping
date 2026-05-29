package com.bookkeeping.controller;

import com.bookkeeping.entity.Bill;
import com.bookkeeping.entity.StatsVO;
import com.bookkeeping.entity.User;
import com.bookkeeping.service.BillService;
import com.bookkeeping.service.UserService;
import com.bookkeeping.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class BillController {

    @Autowired
    private BillService billService;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    private Integer getUserId(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        String username = jwtUtil.getUsernameFromToken(token);
        return userService.findByUsername(username).getId();
    }

    @GetMapping("/bills")
    public Map<String, Object> getBills(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return billService.findAll(getUserId(authHeader), type, category, startDate, endDate, page, size);
    }

    @PostMapping("/bills")
    public Bill addBill(@RequestHeader("Authorization") String authHeader,
                        @RequestBody Bill bill) {
        bill.setUserId(getUserId(authHeader));
        return billService.insert(bill);
    }

    @PutMapping("/bills")
    public int updateBill(@RequestHeader("Authorization") String authHeader,
                          @RequestBody Bill bill) {
        bill.setUserId(getUserId(authHeader));
        return billService.update(bill);
    }

    @DeleteMapping("/bills/{id}")
    public int deleteBill(@RequestHeader("Authorization") String authHeader,
                          @PathVariable Integer id) {
        return billService.delete(id, getUserId(authHeader));
    }

    @GetMapping("/stats")
    public StatsVO getStats(@RequestHeader("Authorization") String authHeader,
                            @RequestParam(required = false) String startDate,
                            @RequestParam(required = false) String endDate) {
        return billService.getStats(getUserId(authHeader), startDate, endDate);
    }
}
