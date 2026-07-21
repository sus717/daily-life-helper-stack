package com.life.helper.mapper;

import com.life.helper.entity.Countdown;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface CountdownMapper {
    
    List<Countdown> listAll(@Param("userId") Long userId);
    
    Countdown getById(@Param("id") Long id, @Param("userId") Long userId);
    
    int insert(Countdown countdown);
    
    int update(Countdown countdown);
    
    int delete(@Param("id") Long id, @Param("userId") Long userId);
}
