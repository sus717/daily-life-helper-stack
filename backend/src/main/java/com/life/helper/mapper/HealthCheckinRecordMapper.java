package com.life.helper.mapper;

import com.life.helper.entity.HealthCheckinRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.time.LocalDate;
import java.util.List;

@Mapper
public interface HealthCheckinRecordMapper {
    
    void insert(HealthCheckinRecord record);
    
    void update(HealthCheckinRecord record);
    
    HealthCheckinRecord selectByItemAndDate(@Param("userId") Integer userId, 
                                            @Param("itemId") Long itemId, 
                                            @Param("checkinDate") LocalDate checkinDate);
    
    List<HealthCheckinRecord> selectByDate(@Param("userId") Integer userId, 
                                           @Param("checkinDate") LocalDate checkinDate);
    
    List<HealthCheckinRecord> selectByMonth(@Param("userId") Integer userId, 
                                            @Param("year") Integer year, 
                                            @Param("month") Integer month);
    
    List<HealthCheckinRecord> selectRecentDays(@Param("userId") Integer userId, 
                                               @Param("days") Integer days);
    
    void deleteByItemId(@Param("itemId") Long itemId);
}
