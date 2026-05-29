package com.bookkeeping.service;

import com.bookkeeping.entity.Budget;
import com.bookkeeping.mapper.BudgetMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BudgetService {

    @Autowired
    private BudgetMapper budgetMapper;

    public Budget getBudget(Integer userId, String month) {
        return budgetMapper.findByUserAndMonth(userId, month);
    }

    public void saveBudget(Integer userId, String month, Double amount) {
        Budget budget = new Budget();
        budget.setUserId(userId);
        budget.setMonth(month);
        budget.setAmount(amount);
        budgetMapper.save(budget);
    }
}
