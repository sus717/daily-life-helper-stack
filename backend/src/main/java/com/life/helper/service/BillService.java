package com.life.helper.service;

import com.life.helper.entity.Bill;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 收支记账服务接口 - 支持二级分类
 */
public interface BillService {
    
    /**
     * 新增账单
     */
    Bill addBill(Bill bill);
    
    /**
     * 修改账单
     */
    Bill updateBill(Bill bill);
    
    /**
     * 删除账单
     */
    void deleteBill(Long id, Long userId);
    
    /**
     * 根据ID查询账单
     */
    Bill getBillById(Long id, Long userId);
    
    /**
     * 查询账单列表（支持分类筛选）
     */
    List<Bill> listBills(Long userId, String type, Long categoryId, Long parentCategoryId, 
                         LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * 月度收支统计
     */
    Map<String, Object> getMonthlyStats(Long userId, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * 按一级分类统计收入
     */
    List<Map<String, Object>> getIncomeByParentCategory(Long userId, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * 按一级分类统计支出
     */
    List<Map<String, Object>> getExpenseByParentCategory(Long userId, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * 按二级分类统计收入
     */
    List<Map<String, Object>> getIncomeByCategory(Long userId, Long parentId, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * 按二级分类统计支出
     */
    List<Map<String, Object>> getExpenseByCategory(Long userId, Long parentId, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * 清空当月记录
     */
    void clearMonth(Long userId, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * 批量删除账单
     */
    void deleteBatch(List<Long> ids, Long userId);
}
