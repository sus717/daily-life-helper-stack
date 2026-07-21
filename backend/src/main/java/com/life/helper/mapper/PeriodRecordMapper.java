package com.life.helper.mapper;

import com.life.helper.entity.PeriodRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface PeriodRecordMapper {
    
    List<PeriodRecord> listAll(@Param("userId") Long userId);
    
    PeriodRecord getById(@Param("id") Long id, @Param("userId") Long userId);
    
    int insert(PeriodRecord record);
    
    int update(PeriodRecord record);
    
    int delete(@Param("id") Long id, @Param("userId") Long userId);
}