package com.life.helper.service;

import com.life.helper.dto.RecurringTaskRequest;
import com.life.helper.entity.RecurringTask;
import com.life.helper.mapper.RecurringTaskMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
public class RecurringTaskService {
    
    @Autowired
    private RecurringTaskMapper recurringTaskMapper;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    public List<RecurringTask> listAll(Long userId) {
        return recurringTaskMapper.listAll(userId);
    }
    
    public RecurringTask getById(Long id, Long userId) {
        return recurringTaskMapper.getById(id, userId);
    }
    
    @Transactional
    public RecurringTask addTask(RecurringTaskRequest request) {
        if (request.getUserId() == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("任务名称不能为空");
        }
        if (request.getPeriod() == null || request.getPeriod().trim().isEmpty()) {
            throw new IllegalArgumentException("重复周期不能为空");
        }
        if (request.getNextDate() == null || request.getNextDate().trim().isEmpty()) {
            throw new IllegalArgumentException("下次执行日期不能为空");
        }
        RecurringTask task = new RecurringTask();
        task.setUserId(request.getUserId());
        task.setName(request.getName());
        task.setPeriod(request.getPeriod());
        task.setNextDate(parseDate(request.getNextDate()));
        task.setIsActive(request.getIsActive() != null ? request.getIsActive() : 1);
        recurringTaskMapper.insert(task);
        return task;
    }
    
    @Transactional
    public RecurringTask updateTask(RecurringTaskRequest request) {
        if (request.getId() == null) {
            throw new IllegalArgumentException("ID不能为空");
        }
        if (request.getUserId() == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        RecurringTask existingTask = recurringTaskMapper.getById(request.getId(), request.getUserId());
        if (existingTask == null) {
            throw new IllegalArgumentException("周期任务不存在");
        }
        RecurringTask task = new RecurringTask();
        task.setId(request.getId());
        task.setUserId(request.getUserId());
        task.setName(request.getName());
        task.setPeriod(request.getPeriod());
        LocalDate nextDate = parseDate(request.getNextDate());
        task.setNextDate(nextDate);
        task.setIsActive(request.getIsActive() != null ? request.getIsActive() : existingTask.getIsActive());
        recurringTaskMapper.update(task);
        return recurringTaskMapper.getById(request.getId(), request.getUserId());
    }
    
    @Transactional
    public void deleteTask(Long id, Long userId) {
        recurringTaskMapper.delete(id, userId);
    }
    
    @Transactional
    public void markExecuted(Long id, Long userId) {
        RecurringTask task = recurringTaskMapper.getById(id, userId);
        if (task != null) {
            LocalDate currentDate = LocalDate.now();
            LocalDate nextDate = task.getNextDate();
            
            if (nextDate.isBefore(currentDate)) {
                nextDate = calculateNextDateFromToday(nextDate, task.getPeriod(), currentDate);
            }
            
            LocalDate newNextDate = calculateNextDate(nextDate, task.getPeriod());
            recurringTaskMapper.markExecuted(id, newNextDate.format(DATE_FORMATTER), userId);
        }
    }
    
    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        return LocalDate.parse(dateStr, DATE_FORMATTER);
    }
    
    private LocalDate calculateNextDateFromToday(LocalDate originalDate, String period, LocalDate today) {
        LocalDate result = originalDate;
        switch (period) {
            case "daily":
                while (result.isBefore(today)) {
                    result = result.plusDays(1);
                }
                break;
            case "weekly":
                while (result.isBefore(today)) {
                    result = result.plusWeeks(1);
                }
                break;
            case "monthly":
                while (result.isBefore(today)) {
                    result = result.plusMonths(1);
                }
                break;
            case "yearly":
                while (result.isBefore(today)) {
                    result = result.plusYears(1);
                }
                break;
            default:
                while (result.isBefore(today)) {
                    result = result.plusDays(1);
                }
        }
        return result;
    }
    
    private LocalDate calculateNextDate(LocalDate currentDate, String period) {
        LocalDate nextDate;
        switch (period) {
            case "daily":
                nextDate = currentDate.plusDays(1);
                break;
            case "weekly":
                nextDate = currentDate.plusWeeks(1);
                break;
            case "monthly":
                nextDate = currentDate.plusMonths(1);
                break;
            case "yearly":
                nextDate = currentDate.plusYears(1);
                break;
            default:
                nextDate = currentDate.plusDays(1);
        }
        return nextDate;
    }
}