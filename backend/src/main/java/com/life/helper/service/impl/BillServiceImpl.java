package com.life.helper.service.impl;

import com.life.helper.common.BusinessException;
import com.life.helper.entity.Bill;
import com.life.helper.mapper.BillMapper;
import com.life.helper.service.BillService;
import com.life.helper.service.BudgetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 收支记账服务实现类 - 支持二级分类
 */
@Service
public class BillServiceImpl implements BillService {

    @Autowired
    private BillMapper billMapper;
    
    @Autowired
    private BudgetService budgetService;

    @Override
    public Bill addBill(Bill bill) {
        if (bill.getMoney() == null) {
            throw new BusinessException("金额不能为空");
        }
        if (bill.getType() == null || bill.getType().isEmpty()) {
            throw new BusinessException("类型不能为空");
        }
        if (bill.getCategoryId() == null) {
            throw new BusinessException("分类不能为空");
        }
        if (bill.getUserId() == null) {
            throw new BusinessException("用户ID不能为空");
        }
        if (bill.getCreateTime() == null) {
            bill.setCreateTime(LocalDateTime.now());
        }
        billMapper.insert(bill);
        budgetService.updateAllUsedAmount(bill.getUserId());
        return billMapper.selectById(bill.getId(), bill.getUserId());
    }

    @Override
    public Bill updateBill(Bill bill) {
        if (bill.getId() == null) {
            throw new BusinessException("ID不能为空");
        }
        if (bill.getUserId() == null) {
            throw new BusinessException("用户ID不能为空");
        }
        Bill existing = billMapper.selectById(bill.getId(), bill.getUserId());
        if (existing == null) {
            throw new BusinessException("账单不存在");
        }
        billMapper.update(bill);
        budgetService.updateAllUsedAmount(bill.getUserId());
        return billMapper.selectById(bill.getId(), bill.getUserId());
    }

    @Override
    public void deleteBill(Long id, Long userId) {
        if (id == null) {
            throw new BusinessException("ID不能为空");
        }
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        billMapper.deleteById(id, userId);
        budgetService.updateAllUsedAmount(userId);
    }

    @Override
    public Bill getBillById(Long id, Long userId) {
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        Bill bill = billMapper.selectById(id, userId);
        if (bill == null) {
            throw new BusinessException("账单不存在");
        }
        return bill;
    }

    @Override
    public List<Bill> listBills(Long userId, String type, Long categoryId, Long parentCategoryId,
                                LocalDateTime startDate, LocalDateTime endDate) {
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        return billMapper.selectList(userId, type, categoryId, parentCategoryId, startDate, endDate);
    }

    @Override
    public Map<String, Object> getMonthlyStats(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        BigDecimal income = billMapper.selectMonthlyIncome(userId, startDate, endDate);
        BigDecimal expense = billMapper.selectMonthlyExpense(userId, startDate, endDate);
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("income", income != null ? income : BigDecimal.ZERO);
        stats.put("expense", expense != null ? expense : BigDecimal.ZERO);
        stats.put("balance", (income != null ? income : BigDecimal.ZERO).subtract(expense != null ? expense : BigDecimal.ZERO));
        stats.put("incomeByParentCategory", billMapper.selectIncomeByParentCategory(userId, startDate, endDate));
        stats.put("expenseByParentCategory", billMapper.selectExpenseByParentCategory(userId, startDate, endDate));
        return stats;
    }

    @Override
    public List<Map<String, Object>> getIncomeByParentCategory(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        return billMapper.selectIncomeByParentCategory(userId, startDate, endDate);
    }

    @Override
    public List<Map<String, Object>> getExpenseByParentCategory(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        return billMapper.selectExpenseByParentCategory(userId, startDate, endDate);
    }

    @Override
    public List<Map<String, Object>> getIncomeByCategory(Long userId, Long parentId, LocalDateTime startDate, LocalDateTime endDate) {
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        return billMapper.selectIncomeByCategory(userId, parentId, startDate, endDate);
    }

    @Override
    public List<Map<String, Object>> getExpenseByCategory(Long userId, Long parentId, LocalDateTime startDate, LocalDateTime endDate) {
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        return billMapper.selectExpenseByCategory(userId, parentId, startDate, endDate);
    }

    @Override
    public void clearMonth(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        billMapper.deleteByMonth(userId, startDate, endDate);
    }

    @Override
    public void deleteBatch(List<Long> ids, Long userId) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("ID列表不能为空");
        }
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        billMapper.deleteBatch(ids, userId);
        budgetService.updateAllUsedAmount(userId);
    }
}
