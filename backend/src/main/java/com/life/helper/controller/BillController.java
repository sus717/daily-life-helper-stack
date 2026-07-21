package com.life.helper.controller;

import com.life.helper.common.Result;
import com.life.helper.entity.Bill;
import com.life.helper.service.BillService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;

/**
 * 收支记账控制器 - 支持二级分类和自定义日期
 * 接口前缀：/api/bill
 */
@RestController
@RequestMapping("/api/bill")
public class BillController {

    private static final Logger logger = LoggerFactory.getLogger(BillController.class);

    @Autowired
    private BillService billService;

    /**
     * 新增账单
     */
    @PostMapping("/add")
    public Result<Bill> addBill(@RequestBody Bill bill) {
        Bill result = billService.addBill(bill);
        return Result.success("新增成功", result);
    }

    /**
     * 修改账单
     */
    @PutMapping("/update")
    public Result<Bill> updateBill(@RequestBody Bill bill) {
        Bill result = billService.updateBill(bill);
        return Result.success("修改成功", result);
    }

    /**
     * 删除账单
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteBill(@PathVariable Long id, @RequestParam Long userId) {
        billService.deleteBill(id, userId);
        return Result.success("删除成功", null);
    }

    /**
     * 查询账单（支持分类筛选和月份筛选）
     */
    @GetMapping("/list")
    public Result<List<Bill>> listBills(
            @RequestParam Long userId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long parentCategoryId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endDate,
            @RequestParam(required = false) String month) {
        
        logger.info("listBills - 接收到参数: userId={}, type={}, month={}, startDate={}, endDate={}", userId, type, month, startDate, endDate);
        
        if (month != null && !month.isEmpty()) {
            try {
                String[] parts = month.split("-");
                if (parts.length == 2) {
                    int year = Integer.parseInt(parts[0]);
                    int targetMonth = Integer.parseInt(parts[1]);
                    startDate = LocalDateTime.of(year, targetMonth, 1, 0, 0, 0);
                    endDate = startDate.with(TemporalAdjusters.lastDayOfMonth()).with(LocalTime.MAX);
                    logger.info("month参数转换后: startDate={}, endDate={}", startDate, endDate);
                } else {
                    logger.warn("month参数格式不正确: {}", month);
                }
            } catch (NumberFormatException e) {
                logger.warn("month参数解析失败: {}", month, e);
            }
        }
        
        List<Bill> list = billService.listBills(userId, type, categoryId, parentCategoryId, startDate, endDate);
        logger.info("查询结果: 共{}条记录", list.size());
        return Result.success(list);
    }

    /**
     * 收支统计（支持周期切换）
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats(
            @RequestParam Long userId,
            @RequestParam(required = false) String period,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startDate, endDate;
        
        String targetPeriod = period != null ? period : "month";
        
        if ("week".equals(targetPeriod)) {
            LocalDate weekStart = now.toLocalDate().with(java.time.DayOfWeek.MONDAY);
            startDate = LocalDateTime.of(weekStart, LocalTime.MIN);
            endDate = LocalDateTime.of(weekStart.plusDays(6), LocalTime.MAX);
        } else if ("year".equals(targetPeriod)) {
            int targetYear = year != null ? year : now.getYear();
            startDate = LocalDateTime.of(targetYear, 1, 1, 0, 0, 0);
            endDate = LocalDateTime.of(targetYear, 12, 31, 23, 59, 59);
        } else {
            int targetYear = year != null ? year : now.getYear();
            int targetMonth = month != null ? month : now.getMonthValue();
            startDate = LocalDateTime.of(targetYear, targetMonth, 1, 0, 0, 0);
            endDate = startDate.with(TemporalAdjusters.lastDayOfMonth()).with(LocalTime.MAX);
        }
        
        Map<String, Object> stats = billService.getMonthlyStats(userId, startDate, endDate);
        return Result.success(stats);
    }

    /**
     * 按一级分类统计收入
     */
    @GetMapping("/income/parent")
    public Result<List<Map<String, Object>>> getIncomeByParentCategory(
            @RequestParam Long userId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        LocalDateTime now = LocalDateTime.now();
        int targetYear = year != null ? year : now.getYear();
        int targetMonth = month != null ? month : now.getMonthValue();
        
        LocalDateTime startDate = LocalDateTime.of(targetYear, targetMonth, 1, 0, 0, 0);
        LocalDateTime endDate = startDate.with(TemporalAdjusters.lastDayOfMonth()).with(LocalTime.MAX);
        
        List<Map<String, Object>> list = billService.getIncomeByParentCategory(userId, startDate, endDate);
        return Result.success(list);
    }

    /**
     * 按一级分类统计支出
     */
    @GetMapping("/expense/parent")
    public Result<List<Map<String, Object>>> getExpenseByParentCategory(
            @RequestParam Long userId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        LocalDateTime now = LocalDateTime.now();
        int targetYear = year != null ? year : now.getYear();
        int targetMonth = month != null ? month : now.getMonthValue();
        
        LocalDateTime startDate = LocalDateTime.of(targetYear, targetMonth, 1, 0, 0, 0);
        LocalDateTime endDate = startDate.with(TemporalAdjusters.lastDayOfMonth()).with(LocalTime.MAX);
        
        List<Map<String, Object>> list = billService.getExpenseByParentCategory(userId, startDate, endDate);
        return Result.success(list);
    }

    /**
     * 按二级分类统计收入
     */
    @GetMapping("/income/category/{parentId}")
    public Result<List<Map<String, Object>>> getIncomeByCategory(
            @PathVariable Long parentId,
            @RequestParam Long userId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        LocalDateTime now = LocalDateTime.now();
        int targetYear = year != null ? year : now.getYear();
        int targetMonth = month != null ? month : now.getMonthValue();
        
        LocalDateTime startDate = LocalDateTime.of(targetYear, targetMonth, 1, 0, 0, 0);
        LocalDateTime endDate = startDate.with(TemporalAdjusters.lastDayOfMonth()).with(LocalTime.MAX);
        
        List<Map<String, Object>> list = billService.getIncomeByCategory(userId, parentId, startDate, endDate);
        return Result.success(list);
    }

    /**
     * 按二级分类统计支出
     */
    @GetMapping("/expense/category/{parentId}")
    public Result<List<Map<String, Object>>> getExpenseByCategory(
            @PathVariable Long parentId,
            @RequestParam Long userId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        LocalDateTime now = LocalDateTime.now();
        int targetYear = year != null ? year : now.getYear();
        int targetMonth = month != null ? month : now.getMonthValue();
        
        LocalDateTime startDate = LocalDateTime.of(targetYear, targetMonth, 1, 0, 0, 0);
        LocalDateTime endDate = startDate.with(TemporalAdjusters.lastDayOfMonth()).with(LocalTime.MAX);
        
        List<Map<String, Object>> list = billService.getExpenseByCategory(userId, parentId, startDate, endDate);
        return Result.success(list);
    }

    /**
     * 清空当月记录
     */
    @DeleteMapping("/clear")
    public Result<Void> clearMonth(
            @RequestParam Long userId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        LocalDateTime now = LocalDateTime.now();
        int targetYear = year != null ? year : now.getYear();
        int targetMonth = month != null ? month : now.getMonthValue();
        
        LocalDateTime startDate = LocalDateTime.of(targetYear, targetMonth, 1, 0, 0, 0);
        LocalDateTime endDate = startDate.with(TemporalAdjusters.lastDayOfMonth()).with(LocalTime.MAX);
        
        billService.clearMonth(userId, startDate, endDate);
        return Result.success("清空成功", null);
    }
    
    /**
     * 批量删除账单
     */
    @DeleteMapping("/batch")
    public Result<Void> deleteBatch(@RequestParam Long userId, @RequestBody List<Long> ids) {
        billService.deleteBatch(ids, userId);
        return Result.success("批量删除成功", null);
    }
}
