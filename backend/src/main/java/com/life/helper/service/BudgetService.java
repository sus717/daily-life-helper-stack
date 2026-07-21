package com.life.helper.service;

import com.life.helper.entity.Budget;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface BudgetService {
    
    Budget setBudget(Budget budget);
    
    Budget getCurrentBudget(String period, Long userId);
    
    Map<String, Object> getBudgetStats(String period, Long userId);
    
    List<Budget> getAllBudgets(Long userId);
    
    void deleteBudget(Long id, Long userId);
    
    void updateAllUsedAmount(Long userId);
}