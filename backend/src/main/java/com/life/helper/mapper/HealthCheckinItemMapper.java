package com.life.helper.mapper;

import com.life.helper.entity.HealthCheckinItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface HealthCheckinItemMapper {
    
    void insert(HealthCheckinItem item);
    
    void update(HealthCheckinItem item);
    
    void delete(@Param("id") Long id);
    
    HealthCheckinItem selectById(@Param("id") Long id);
    
    List<HealthCheckinItem> selectByUserId(@Param("userId") Integer userId);
    
    List<HealthCheckinItem> selectActiveByUserId(@Param("userId") Integer userId);
}