package com.bookkeeping.service;

import com.bookkeeping.entity.Reminder;
import com.bookkeeping.mapper.ReminderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReminderService {

    @Autowired
    private ReminderMapper reminderMapper;

    public List<Reminder> findByUserId(Integer userId) {
        return reminderMapper.findByUserId(userId);
    }

    public List<Reminder> findUpcoming(Integer userId) {
        return reminderMapper.findUpcoming(userId);
    }

    public int insert(Reminder reminder) {
        return reminderMapper.insert(reminder);
    }

    public int update(Reminder reminder) {
        return reminderMapper.update(reminder);
    }

    public int toggleDone(Integer id, Integer done) {
        return reminderMapper.toggleDone(id, done);
    }

    public int delete(Integer id) {
        return reminderMapper.delete(id);
    }
}
