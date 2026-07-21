package com.life.helper.mapper;

import com.life.helper.entity.RecurringTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface RecurringTaskMapper {
    
    List<RecurringTask> listAll(@Param("userId") Long userId);
    
    RecurringTask getById(@Param("id") Long id, @Param("userId") Long userId);
    
    int insert(RecurringTask task);
    
    int update(RecurringTask task);
    
    int delete(@Param("id") Long id, @Param("userId") Long userId);
    
    int markExecuted(@Param("id") Long id, @Param("nextDate") String nextDate, @Param("userId") Long userId);
}