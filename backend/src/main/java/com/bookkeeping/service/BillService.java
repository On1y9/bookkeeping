package com.bookkeeping.service;

import com.bookkeeping.entity.Bill;
import com.bookkeeping.entity.StatsVO;
import com.bookkeeping.mapper.BillMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class BillService {

    @Autowired
    private BillMapper billMapper;

    public Map<String, Object> findAll(Integer userId, String type, String category,
                                        String startDate, String endDate, int page, int size) {
        int offset = (page - 1) * size;
        List<Bill> list = billMapper.findAll(userId, type, category, startDate, endDate, offset, size);
        int total = billMapper.count(userId, type, category, startDate, endDate);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("list", list);
        result.put("total", total);
        return result;
    }

    public Bill insert(Bill bill) {
        billMapper.insert(bill);
        return bill;
    }

    public int update(Bill bill) {
        return billMapper.update(bill);
    }

    public int delete(Integer id, Integer userId) {
        return billMapper.delete(id, userId);
    }

    public StatsVO getStats(Integer userId, String startDate, String endDate) {
        List<Map<String, Object>> typeSum = billMapper.getTypeSum(userId, startDate, endDate);
        StatsVO stats = new StatsVO();

        for (Map<String, Object> row : typeSum) {
            String type = (String) row.get("type");
            Double total = ((Number) row.get("total")).doubleValue();
            if ("收入".equals(type)) {
                stats.setTotalIncome(total);
            } else if ("支出".equals(type)) {
                stats.setTotalExpense(total);
            }
        }

        stats.setCategoryData(billMapper.getCategoryExpense(userId, startDate, endDate));
        return stats;
    }
}
