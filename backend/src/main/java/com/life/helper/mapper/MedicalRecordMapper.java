package com.life.helper.mapper;

import com.life.helper.entity.MedicalRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface MedicalRecordMapper {
    
    List<MedicalRecord> listAll(@Param("userId") Long userId);
    
    MedicalRecord getById(@Param("id") Long id, @Param("userId") Long userId);
    
    int insert(MedicalRecord record);
    
    int update(MedicalRecord record);
    
    int delete(@Param("id") Long id, @Param("userId") Long userId);
}