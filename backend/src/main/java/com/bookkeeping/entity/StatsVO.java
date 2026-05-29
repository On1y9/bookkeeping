package com.bookkeeping.entity;

import java.util.List;
import java.util.Map;

public class StatsVO {
    private Double totalIncome;
    private Double totalExpense;
    private List<Map<String, Object>> categoryData;

    public Double getTotalIncome() { return totalIncome; }
    public void setTotalIncome(Double totalIncome) { this.totalIncome = totalIncome; }

    public Double getTotalExpense() { return totalExpense; }
    public void setTotalExpense(Double totalExpense) { this.totalExpense = totalExpense; }

    public List<Map<String, Object>> getCategoryData() { return categoryData; }
    public void setCategoryData(List<Map<String, Object>> categoryData) { this.categoryData = categoryData; }
}
