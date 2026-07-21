package com.life.helper.controller;

import com.life.helper.common.Result;
import com.life.helper.entity.Todo;
import com.life.helper.service.TodoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 待办日程控制器 - 支持四象限
 * 接口前缀：/api/todo
 */
@RestController
@RequestMapping("/api/todo")
public class TodoController {

    @Autowired
    private TodoService todoService;

    /**
     * 新增待办
     */
    @PostMapping("/add")
    public Result<Todo> addTodo(@RequestBody Todo todo) {
        Todo result = todoService.addTodo(todo);
        return Result.success("新增成功", result);
    }

    /**
     * 修改待办
     */
    @PutMapping("/update")
    public Result<Todo> updateTodo(@RequestBody Todo todo) {
        Todo result = todoService.updateTodo(todo);
        return Result.success("修改成功", result);
    }

    /**
     * 删除待办
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteTodo(@PathVariable Long id, @RequestParam Long userId) {
        todoService.deleteTodo(id, userId);
        return Result.success("删除成功", null);
    }

    /**
     * 一键删除所有已完成的待办
     */
    @DeleteMapping("/finished")
    public Result<Void> deleteFinished(@RequestParam Long userId) {
        todoService.deleteFinished(userId);
        return Result.success("已完成待办清除成功", null);
    }

    /**
     * 查询待办列表（支持筛选）
     */
    @GetMapping("/list")
    public Result<List<Todo>> listTodos(
            @RequestParam(required = false) Integer isFinish,
            @RequestParam(required = false) Integer quadrant,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endDate,
            @RequestParam Long userId) {
        List<Todo> list = todoService.listTodos(userId, isFinish, quadrant, startDate, endDate);
        return Result.success(list);
    }

    /**
     * 查询今日待办
     */
    @GetMapping("/today")
    public Result<List<Todo>> listTodayTodos(@RequestParam Long userId) {
        List<Todo> list = todoService.listTodayTodos(userId);
        return Result.success(list);
    }

    /**
     * 查询本周待办
     */
    @GetMapping("/week")
    public Result<List<Todo>> listWeekTodos(@RequestParam Long userId) {
        List<Todo> list = todoService.listWeekTodos(userId);
        return Result.success(list);
    }

    /**
     * 按四象限查询待办
     */
    @GetMapping("/quadrant/{quadrant}")
    public Result<List<Todo>> listByQuadrant(@PathVariable Integer quadrant, @RequestParam Long userId) {
        List<Todo> list = todoService.listByQuadrant(userId, quadrant);
        return Result.success(list);
    }

    /**
     * 查询没有四象限的待办
     */
    @GetMapping("/null-quadrant")
    public Result<List<Todo>> listNullQuadrant(@RequestParam Long userId) {
        List<Todo> list = todoService.listNullQuadrant(userId);
        return Result.success(list);
    }

    /**
     * 标记完成/未完成
     */
    @PutMapping("/finish/{id}")
    public Result<Void> toggleFinish(@PathVariable Long id, @RequestParam Integer isFinish, @RequestParam Long userId) {
        todoService.toggleFinish(id, isFinish, userId);
        return Result.success("状态已更新", null);
    }

    /**
     * 获取统计信息
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats(@RequestParam Long userId) {
        Map<String, Object> stats = todoService.getStats(userId);
        return Result.success(stats);
    }

    /**
     * 根据ID查询待办
     */
    @GetMapping("/{id}")
    public Result<Todo> getTodoById(@PathVariable Long id, @RequestParam Long userId) {
        Todo todo = todoService.getTodoById(id, userId);
        return Result.success(todo);
    }
}
