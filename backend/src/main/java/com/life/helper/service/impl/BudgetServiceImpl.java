package com.life.helper.service.impl;

import com.life.helper.entity.Budget;
import com.life.helper.mapper.BudgetMapper;
import com.life.helper.mapper.BillMapper;
import com.life.helper.service.BudgetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BudgetServiceImpl implements BudgetService {

    @Autowired
    private BudgetMapper budgetMapper;

    @Autowired
    private BillMapper billMapper;

    @Override
    public Budget setBudget(Budget budget) {
        if (budget.getUserId() == null) {
            throw new RuntimeException("用户ID不能为空");
        }
        if (budget.getAmount() == null || budget.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("预算金额必须大于0");
        }
        if (budget.getPeriod() == null || budget.getPeriod().isEmpty()) {
            throw new RuntimeException("周期不能为空");
        }
        
        Long userId = budget.getUserId();
        LocalDate now = LocalDate.now();
        
        if ("month".equals(budget.getPeriod())) {
            LocalDate startDate = LocalDate.of(now.getYear(), now.getMonthValue(), 1);
            LocalDate endDate = startDate.with(TemporalAdjusters.lastDayOfMonth());
            budget.setStartDate(startDate);
            budget.setEndDate(endDate);
            
            Budget existing = budgetMapper.selectMonthlyBudget(now.getYear(), now.getMonthValue(), userId);
            if (existing != null) {
                budget.setId(existing.getId());
                budgetMapper.update(budget);
                Budget result = budgetMapper.selectById(existing.getId(), userId);
                calculateUsedAmount(result, userId);
                return result;
            }
        } else if ("week".equals(budget.getPeriod())) {
            LocalDate weekStart = now.with(java.time.DayOfWeek.MONDAY);
            LocalDate weekEnd = weekStart.plusDays(6);
            budget.setStartDate(weekStart);
            budget.setEndDate(weekEnd);
            
            Budget existing = budgetMapper.selectWeeklyBudget(weekStart, userId);
            if (existing != null) {
                budget.setId(existing.getId());
                budgetMapper.update(budget);
                Budget result = budgetMapper.selectById(existing.getId(), userId);
                calculateUsedAmount(result, userId);
                return result;
            }
        } else if ("year".equals(budget.getPeriod())) {
            LocalDate startDate = LocalDate.of(now.getYear(), 1, 1);
            LocalDate endDate = LocalDate.of(now.getYear(), 12, 31);
            budget.setStartDate(startDate);
            budget.setEndDate(endDate);
            
            Budget existing = budgetMapper.selectYearlyBudget(now.getYear(), userId);
            if (existing != null) {
                budget.setId(existing.getId());
                budgetMapper.update(budget);
                Budget result = budgetMapper.selectById(existing.getId(), userId);
                calculateUsedAmount(result, userId);
                return result;
            }
        }
        
        budgetMapper.insert(budget);
        calculateUsedAmount(budget, userId);
        return budget;
    }

    @Override
    public Budget getCurrentBudget(String period, Long userId) {
        return budgetMapper.selectCurrentBudget(period, userId);
    }

    @Override
    public Map<String, Object> getBudgetStats(String period, Long userId) {
        Map<String, Object> stats = new HashMap<>();
        
        LocalDate now = LocalDate.now();
        LocalDateTime startDate, endDate;
        
        if ("month".equals(period)) {
            startDate = LocalDateTime.of(now.getYear(), now.getMonthValue(), 1, 0, 0, 0);
            endDate = startDate.with(TemporalAdjusters.lastDayOfMonth()).with(LocalTime.MAX);
        } else if ("week".equals(period)) {
            startDate = LocalDateTime.of(now.with(java.time.DayOfWeek.MONDAY), LocalTime.MIN);
            endDate = LocalDateTime.of(now.with(java.time.DayOfWeek.SUNDAY), LocalTime.MAX);
        } else {
            startDate = LocalDateTime.of(now.getYear(), 1, 1, 0, 0, 0);
            endDate = LocalDateTime.of(now.getYear(), 12, 31, 23, 59, 59);
        }
        
        BigDecimal expense = billMapper.selectMonthlyExpense(userId, startDate, endDate);
        expense = expense != null ? expense : BigDecimal.ZERO;
        
        Budget budget = budgetMapper.selectCurrentBudget(period, userId);
        BigDecimal budgetAmount = budget != null ? budget.getAmount() : BigDecimal.ZERO;
        
        BigDecimal remaining = budgetAmount.subtract(expense);
        boolean overBudget = remaining.compareTo(BigDecimal.ZERO) < 0;
        
        stats.put("budget", budgetAmount);
        stats.put("expense", expense);
        stats.put("remaining", remaining);
        stats.put("overBudget", overBudget);
        stats.put("percentage", budgetAmount.compareTo(BigDecimal.ZERO) > 0 ? 
            (expense.multiply(BigDecimal.valueOf(100)).divide(budgetAmount, 2, BigDecimal.ROUND_HALF_UP)).doubleValue() : 0);
        
        return stats;
    }

    private void calculateUsedAmount(Budget budget, Long userId) {
        LocalDateTime startDate = LocalDateTime.of(budget.getStartDate(), LocalTime.MIN);
        LocalDateTime endDate = LocalDateTime.of(budget.getEndDate(), LocalTime.MAX);
        BigDecimal expense = billMapper.selectMonthlyExpense(userId, startDate, endDate);
        BigDecimal usedAmount = expense != null ? expense : BigDecimal.ZERO;
        budget.setUsedAmount(usedAmount);
        budgetMapper.updateUsedAmount(budget.getId(), usedAmount, userId);
    }

    @Override
    public List<Budget> getAllBudgets(Long userId) {
        List<Budget> budgets = budgetMapper.selectAll(userId);
        for (Budget budget : budgets) {
            calculateUsedAmount(budget, userId);
        }
        return budgets;
    }

    @Override
    public void deleteBudget(Long id, Long userId) {
        if (id == null) {
            throw new RuntimeException("ID不能为空");
        }
        budgetMapper.deleteById(id, userId);
    }

    @Override
    public void updateAllUsedAmount(Long userId) {
        List<Budget> budgets = budgetMapper.selectAll(userId);
        for (Budget budget : budgets) {
            calculateUsedAmount(budget, userId);
        }
    }
}