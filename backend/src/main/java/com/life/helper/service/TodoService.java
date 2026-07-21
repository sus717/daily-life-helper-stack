package com.life.helper.service;

import com.life.helper.entity.Todo;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface TodoService {
    
    Todo addTodo(Todo todo);
    
    Todo updateTodo(Todo todo);
    
    void deleteTodo(Long id, Long userId);
    
    Todo getTodoById(Long id, Long userId);
    
    List<Todo> listTodos(Long userId, Integer isFinish, Integer quadrant, LocalDateTime startDate, LocalDateTime endDate);
    
    List<Todo> listTodayTodos(Long userId);
    
    List<Todo> listWeekTodos(Long userId);
    
    List<Todo> listByQuadrant(Long userId, Integer quadrant);
    
    List<Todo> listNullQuadrant(Long userId);
    
    void toggleFinish(Long id, Integer isFinish, Long userId);
    
    Map<String, Object> getStats(Long userId);
    
    void deleteFinished(Long userId);
}