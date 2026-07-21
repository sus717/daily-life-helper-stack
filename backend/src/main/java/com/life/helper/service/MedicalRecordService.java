package com.life.helper.service;

import com.life.helper.entity.MedicalRecord;
import com.life.helper.mapper.MedicalRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class MedicalRecordService {
    
    @Autowired
    private MedicalRecordMapper medicalRecordMapper;
    
    public List<MedicalRecord> listAll(Long userId) {
        return medicalRecordMapper.listAll(userId);
    }
    
    public MedicalRecord getById(Long id, Long userId) {
        return medicalRecordMapper.getById(id, userId);
    }
    
    @Transactional
    public MedicalRecord addRecord(MedicalRecord record) {
        if (record.getUserId() == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        if (record.getDiagnosis() == null || record.getDiagnosis().trim().isEmpty()) {
            throw new IllegalArgumentException("诊断不能为空");
        }
        if (record.getVisitDate() == null) {
            throw new IllegalArgumentException("就诊日期不能为空");
        }
        medicalRecordMapper.insert(record);
        return record;
    }
    
    @Transactional
    public MedicalRecord updateRecord(MedicalRecord record) {
        if (record.getId() == null) {
            throw new IllegalArgumentException("ID不能为空");
        }
        if (record.getUserId() == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        medicalRecordMapper.update(record);
        return record;
    }
    
    @Transactional
    public void deleteRecord(Long id, Long userId) {
        medicalRecordMapper.delete(id, userId);
    }
}