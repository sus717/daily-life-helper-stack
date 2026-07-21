package com.life.helper.controller;

import com.life.helper.common.Result;
import com.life.helper.dto.RecurringTaskRequest;
import com.life.helper.entity.RecurringTask;
import com.life.helper.service.RecurringTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/recurring")
public class RecurringTaskController {
    
    @Autowired
    private RecurringTaskService recurringTaskService;
    
    @GetMapping("/list")
    public Result<List<RecurringTask>> listTasks(@RequestParam Long userId) {
        List<RecurringTask> list = recurringTaskService.listAll(userId);
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result<RecurringTask> getTask(@PathVariable Long id, @RequestParam Long userId) {
        RecurringTask task = recurringTaskService.getById(id, userId);
        return Result.success(task);
    }
    
    @PostMapping("/add")
    public Result<RecurringTask> addTask(@RequestBody RecurringTaskRequest request) {
        RecurringTask result = recurringTaskService.addTask(request);
        return Result.success("新增成功", result);
    }
    
    @PutMapping("/update")
    public Result<RecurringTask> updateTask(@RequestBody RecurringTaskRequest request) {
        RecurringTask result = recurringTaskService.updateTask(request);
        return Result.success("修改成功", result);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteTask(@PathVariable Long id, @RequestParam Long userId) {
        recurringTaskService.deleteTask(id, userId);
        return Result.success("删除成功", null);
    }
    
    @PutMapping("/execute/{id}")
    public Result<Void> markExecuted(@PathVariable Long id, @RequestParam Long userId) {
        recurringTaskService.markExecuted(id, userId);
        return Result.success("已完成，下次时间已更新", null);
    }
}