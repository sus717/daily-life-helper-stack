package com.life.helper.mapper;

import com.life.helper.entity.Expiring;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface ExpiringMapper {
    
    int insert(Expiring expiring);
    
    int update(Expiring expiring);
    
    int deleteById(@Param("id") Long id, @Param("userId") Long userId);
    
    Expiring selectById(@Param("id") Long id, @Param("userId") Long userId);
    
    List<Expiring> selectList(@Param("categoryId") Long categoryId, @Param("userId") Long userId);
    
    List<Expiring> selectExpiringSoon(@Param("days") Integer days, @Param("userId") Long userId);
    
    List<Expiring> selectExpired(@Param("userId") Long userId);
    
    Map<String, Object> selectStats(@Param("userId") Long userId);
    
    int deleteExpired(@Param("userId") Long userId);
    
    int countUrgent(@Param("days") Integer days, @Param("userId") Long userId);
}