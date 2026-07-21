package com.life.helper.mapper;

import com.life.helper.entity.MedicalExam;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface MedicalExamMapper {
    
    List<MedicalExam> listAll(@Param("userId") Long userId);
    
    MedicalExam getById(@Param("id") Long id, @Param("userId") Long userId);
    
    int insert(MedicalExam exam);
    
    int update(MedicalExam exam);
    
    int delete(@Param("id") Long id, @Param("userId") Long userId);
}