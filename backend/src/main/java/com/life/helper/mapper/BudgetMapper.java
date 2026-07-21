package com.life.helper.mapper;

import com.life.helper.entity.Budget;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Mapper
public interface BudgetMapper {
    
    int insert(Budget budget);
    
    int update(Budget budget);
    
    int deleteById(@Param("id") Long id, @Param("userId") Long userId);
    
    Budget selectById(@Param("id") Long id, @Param("userId") Long userId);
    
    Budget selectMonthlyBudget(@Param("year") Integer year, @Param("month") Integer month, @Param("userId") Long userId);
    
    Budget selectWeeklyBudget(@Param("weekStart") LocalDate weekStart, @Param("userId") Long userId);
    
    Budget selectYearlyBudget(@Param("year") Integer year, @Param("userId") Long userId);
    
    List<Budget> selectAll(@Param("userId") Long userId);
    
    Budget selectCurrentBudget(@Param("period") String period, @Param("userId") Long userId);
    
    int updateUsedAmount(@Param("id") Long id, @Param("usedAmount") BigDecimal usedAmount, @Param("userId") Long userId);
}