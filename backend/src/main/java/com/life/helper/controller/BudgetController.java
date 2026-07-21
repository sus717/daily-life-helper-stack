package com.life.helper.controller;

import com.life.helper.common.Result;
import com.life.helper.entity.Budget;
import com.life.helper.service.BudgetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/budget")
public class BudgetController {

    @Autowired
    private BudgetService budgetService;

    @PostMapping("/set")
    public Result<Budget> setBudget(@RequestBody Budget budget) {
        Budget result = budgetService.setBudget(budget);
        return Result.success("设置成功", result);
    }

    @PostMapping("/add")
    public Result<Budget> addBudget(@RequestBody Budget budget) {
        Budget result = budgetService.setBudget(budget);
        return Result.success("新增成功", result);
    }

    @PutMapping("/update")
    public Result<Budget> updateBudget(@RequestBody Budget budget) {
        Budget result = budgetService.setBudget(budget);
        return Result.success("修改成功", result);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteBudget(@PathVariable Long id, @RequestParam Long userId) {
        budgetService.deleteBudget(id, userId);
        return Result.success("删除成功", null);
    }

    @GetMapping("/list")
    public Result<List<Budget>> listBudgets(@RequestParam Long userId) {
        List<Budget> list = budgetService.getAllBudgets(userId);
        return Result.success(list);
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getBudgetStats(@RequestParam Long userId) {
        Map<String, Object> stats = budgetService.getBudgetStats("month", userId);
        return Result.success(stats);
    }

    @GetMapping("/current/{period}")
    public Result<Budget> getCurrentBudget(@PathVariable String period, @RequestParam Long userId) {
        Budget budget = budgetService.getCurrentBudget(period, userId);
        return Result.success(budget);
    }

    @GetMapping("/stats/{period}")
    public Result<Map<String, Object>> getBudgetStatsByPeriod(@PathVariable String period, @RequestParam Long userId) {
        Map<String, Object> stats = budgetService.getBudgetStats(period, userId);
        return Result.success(stats);
    }

    @GetMapping("/all")
    public Result<List<Budget>> getAllBudgets(@RequestParam Long userId) {
        List<Budget> list = budgetService.getAllBudgets(userId);
        return Result.success(list);
    }
}