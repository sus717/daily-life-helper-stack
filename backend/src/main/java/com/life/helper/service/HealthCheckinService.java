package com.life.helper.service;

import com.life.helper.dto.HealthCheckinDTO;
import com.life.helper.entity.HealthCheckinRecord;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface HealthCheckinService {
    
    void saveOrUpdateRecords(Integer userId, LocalDate checkinDate, List<HealthCheckinRecord> records);
    
    HealthCheckinDTO getByDate(Integer userId, LocalDate date);
    
    List<HealthCheckinDTO> getByMonth(Integer userId, Integer year, Integer month);
    
    List<HealthCheckinDTO> getRecentDays(Integer userId, Integer days);
    
    Map<String, Object> getStats(Integer userId);
    
    void deleteByItemId(Long itemId);
}
