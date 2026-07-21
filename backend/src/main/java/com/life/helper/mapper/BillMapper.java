package com.life.helper.mapper;

import com.life.helper.entity.Bill;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 收支记账Mapper接口 - 支持二级分类
 */
@Mapper
public interface BillMapper {
    
    /**
     * 新增账单
     */
    int insert(Bill bill);
    
    /**
     * 修改账单
     */
    int update(Bill bill);
    
    /**
     * 删除账单
     */
    int deleteById(@Param("id") Long id, @Param("userId") Long userId);
    
    /**
     * 根据ID查询账单
     */
    Bill selectById(@Param("id") Long id, @Param("userId") Long userId);
    
    /**
     * 查询账单列表（支持分类筛选）
     */
    List<Bill> selectList(@Param("userId") Long userId,
                          @Param("type") String type, 
                          @Param("categoryId") Long categoryId,
                          @Param("parentCategoryId") Long parentCategoryId,
                          @Param("startDate") LocalDateTime startDate,
                          @Param("endDate") LocalDateTime endDate);
    
    /**
     * 月度收入统计
     */
    BigDecimal selectMonthlyIncome(@Param("userId") Long userId,
                                   @Param("startDate") LocalDateTime startDate, 
                                   @Param("endDate") LocalDateTime endDate);
    
    /**
     * 月度支出统计
     */
    BigDecimal selectMonthlyExpense(@Param("userId") Long userId,
                                    @Param("startDate") LocalDateTime startDate, 
                                    @Param("endDate") LocalDateTime endDate);
    
    /**
     * 按一级分类统计收入
     */
    List<Map<String, Object>> selectIncomeByParentCategory(@Param("userId") Long userId,
                                                           @Param("startDate") LocalDateTime startDate, 
                                                           @Param("endDate") LocalDateTime endDate);
    
    /**
     * 按一级分类统计支出
     */
    List<Map<String, Object>> selectExpenseByParentCategory(@Param("userId") Long userId,
                                                            @Param("startDate") LocalDateTime startDate, 
                                                            @Param("endDate") LocalDateTime endDate);
    
    /**
     * 按二级分类统计收入
     */
    List<Map<String, Object>> selectIncomeByCategory(@Param("userId") Long userId,
                                                     @Param("parentId") Long parentId,
                                                     @Param("startDate") LocalDateTime startDate,
                                                     @Param("endDate") LocalDateTime endDate);
    
    /**
     * 按二级分类统计支出
     */
    List<Map<String, Object>> selectExpenseByCategory(@Param("userId") Long userId,
                                                      @Param("parentId") Long parentId,
                                                      @Param("startDate") LocalDateTime startDate,
                                                      @Param("endDate") LocalDateTime endDate);
    
    /**
     * 清空当月记录
     */
    int deleteByMonth(@Param("userId") Long userId,
                      @Param("startDate") LocalDateTime startDate, 
                      @Param("endDate") LocalDateTime endDate);
    
    /**
     * 批量删除账单
     */
    int deleteBatch(@Param("ids") List<Long> ids, @Param("userId") Long userId);
}
