package com.life.helper.mapper;

import com.life.helper.entity.Todo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface TodoMapper {
    
    int insert(Todo todo);
    
    int update(Todo todo);
    
    int deleteById(@Param("id") Long id, @Param("userId") Long userId);
    
    Todo selectById(@Param("id") Long id, @Param("userId") Long userId);
    
    List<Todo> selectList(@Param("userId") Long userId,
                          @Param("isFinish") Integer isFinish,
                          @Param("quadrant") Integer quadrant,
                          @Param("startDate") LocalDateTime startDate,
                          @Param("endDate") LocalDateTime endDate);
    
    List<Todo> selectToday(@Param("userId") Long userId, @Param("today") LocalDateTime today);
    
    List<Todo> selectWeek(@Param("userId") Long userId, @Param("weekStart") LocalDateTime weekStart, 
                          @Param("weekEnd") LocalDateTime weekEnd);
    
    List<Todo> selectByQuadrant(@Param("userId") Long userId, @Param("quadrant") Integer quadrant);
    
    List<Todo> selectNullQuadrant(@Param("userId") Long userId);
    
    int countTotal(@Param("userId") Long userId);
    
    int countFinished(@Param("userId") Long userId);
    
    int countByQuadrant(@Param("userId") Long userId, @Param("quadrant") Integer quadrant);
    
    int updateFinishStatus(@Param("id") Long id, @Param("isFinish") Integer isFinish, @Param("userId") Long userId);
    
    int deleteFinished(@Param("userId") Long userId);
}