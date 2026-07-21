package com.life.helper.service.impl;

import com.life.helper.common.BusinessException;
import com.life.helper.entity.Todo;
import com.life.helper.mapper.TodoMapper;
import com.life.helper.service.TodoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TodoServiceImpl implements TodoService {

    @Autowired
    private TodoMapper todoMapper;

    @Override
    public Todo addTodo(Todo todo) {
        if (todo.getContent() == null || todo.getContent().isEmpty()) {
            throw new BusinessException("待办内容不能为空");
        }
        if (todo.getIsFinish() == null) {
            todo.setIsFinish(0);
        }
        todoMapper.insert(todo);
        return todo;
    }

    @Override
    public Todo updateTodo(Todo todo) {
        if (todo.getId() == null) {
            throw new BusinessException("ID不能为空");
        }
        Todo existing = todoMapper.selectById(todo.getId(), todo.getUserId());
        if (existing == null) {
            throw new BusinessException("待办不存在");
        }
        todoMapper.update(todo);
        return todoMapper.selectById(todo.getId(), todo.getUserId());
    }

    @Override
    public void deleteTodo(Long id, Long userId) {
        if (id == null) {
            throw new BusinessException("ID不能为空");
        }
        todoMapper.deleteById(id, userId);
    }

    @Override
    public Todo getTodoById(Long id, Long userId) {
        Todo todo = todoMapper.selectById(id, userId);
        if (todo == null) {
            throw new BusinessException("待办不存在");
        }
        return todo;
    }

    @Override
    public List<Todo> listTodos(Long userId, Integer isFinish, Integer quadrant, LocalDateTime startDate, LocalDateTime endDate) {
        return todoMapper.selectList(userId, isFinish, quadrant, startDate, endDate);
    }

    @Override
    public List<Todo> listTodayTodos(Long userId) {
        LocalDateTime today = LocalDateTime.now();
        return todoMapper.selectToday(userId, today);
    }

    @Override
    public List<Todo> listWeekTodos(Long userId) {
        LocalDateTime today = LocalDateTime.now();
        LocalDateTime weekStart = today.with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));
        LocalDateTime weekEnd = today.with(TemporalAdjusters.nextOrSame(java.time.DayOfWeek.SUNDAY));
        return todoMapper.selectWeek(userId, weekStart, weekEnd);
    }

    @Override
    public List<Todo> listByQuadrant(Long userId, Integer quadrant) {
        return todoMapper.selectByQuadrant(userId, quadrant);
    }

    @Override
    public List<Todo> listNullQuadrant(Long userId) {
        return todoMapper.selectNullQuadrant(userId);
    }

    @Override
    public void toggleFinish(Long id, Integer isFinish, Long userId) {
        if (id == null) {
            throw new BusinessException("ID不能为空");
        }
        Todo todo = todoMapper.selectById(id, userId);
        if (todo == null) {
            throw new BusinessException("待办不存在");
        }
        todoMapper.updateFinishStatus(id, isFinish, userId);
    }

    @Override
    public void deleteFinished(Long userId) {
        todoMapper.deleteFinished(userId);
    }

    @Override
    public Map<String, Object> getStats(Long userId) {
        int total = todoMapper.countTotal(userId);
        int finished = todoMapper.countFinished(userId);
        double rate = total > 0 ? (finished * 100.0 / total) : 0;
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", total);
        stats.put("finished", finished);
        stats.put("unfinished", total - finished);
        stats.put("completionRate", Math.round(rate * 100) / 100.0);
        stats.put("quadrant1", todoMapper.countByQuadrant(userId, 1));
        stats.put("quadrant2", todoMapper.countByQuadrant(userId, 2));
        stats.put("quadrant3", todoMapper.countByQuadrant(userId, 3));
        stats.put("quadrant4", todoMapper.countByQuadrant(userId, 4));
        return stats;
    }
}