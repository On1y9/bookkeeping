package com.bookkeeping.controller;

import com.bookkeeping.entity.Reminder;
import com.bookkeeping.entity.User;
import com.bookkeeping.service.ReminderService;
import com.bookkeeping.service.UserService;
import com.bookkeeping.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ReminderController {

    @Autowired
    private ReminderService reminderService;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    private Integer getUserId(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        String username = jwtUtil.getUsernameFromToken(token);
        return userService.findByUsername(username).getId();
    }

    @GetMapping("/reminders")
    public List<Reminder> getReminders(@RequestHeader("Authorization") String authHeader) {
        return reminderService.findByUserId(getUserId(authHeader));
    }

    @GetMapping("/reminders/upcoming")
    public List<Reminder> getUpcoming(@RequestHeader("Authorization") String authHeader) {
        return reminderService.findUpcoming(getUserId(authHeader));
    }

    @PostMapping("/reminders")
    public int addReminder(@RequestHeader("Authorization") String authHeader,
                           @RequestBody Reminder reminder) {
        reminder.setUserId(getUserId(authHeader));
        return reminderService.insert(reminder);
    }

    @PutMapping("/reminders")
    public int updateReminder(@RequestBody Reminder reminder) {
        return reminderService.update(reminder);
    }

    @PutMapping("/reminders/{id}/toggle")
    public int toggleDone(@PathVariable Integer id, @RequestBody Reminder reminder) {
        return reminderService.toggleDone(id, reminder.getDone());
    }

    @DeleteMapping("/reminders/{id}")
    public int deleteReminder(@PathVariable Integer id) {
        return reminderService.delete(id);
    }
}
