package com.life.helper.service;

import com.life.helper.entity.PeriodRecord;
import com.life.helper.mapper.PeriodRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class PeriodRecordService {
    
    @Autowired
    private PeriodRecordMapper periodRecordMapper;
    
    public List<PeriodRecord> listAll(Long userId) {
        return periodRecordMapper.listAll(userId);
    }
    
    public PeriodRecord getById(Long id, Long userId) {
        return periodRecordMapper.getById(id, userId);
    }
    
    @Transactional
    public PeriodRecord addRecord(PeriodRecord record) {
        if (record.getUserId() == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        if (record.getStartDate() == null) {
            throw new IllegalArgumentException("开始日期不能为空");
        }
        if (record.getEndDate() == null) {
            throw new IllegalArgumentException("结束日期不能为空");
        }
        if (record.getStartDate().isAfter(record.getEndDate())) {
            throw new IllegalArgumentException("开始日期不能晚于结束日期");
        }
        periodRecordMapper.insert(record);
        return record;
    }
    
    @Transactional
    public PeriodRecord updateRecord(PeriodRecord record) {
        if (record.getId() == null) {
            throw new IllegalArgumentException("ID不能为空");
        }
        if (record.getUserId() == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        if (record.getStartDate() != null && record.getEndDate() != null 
                && record.getStartDate().isAfter(record.getEndDate())) {
            throw new IllegalArgumentException("开始日期不能晚于结束日期");
        }
        periodRecordMapper.update(record);
        return record;
    }
    
    @Transactional
    public void deleteRecord(Long id, Long userId) {
        periodRecordMapper.delete(id, userId);
    }
}