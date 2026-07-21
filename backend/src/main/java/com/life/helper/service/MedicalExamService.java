package com.life.helper.service;

import com.life.helper.entity.MedicalExam;
import com.life.helper.mapper.MedicalExamMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class MedicalExamService {
    
    @Autowired
    private MedicalExamMapper medicalExamMapper;
    
    public List<MedicalExam> listAll(Long userId) {
        return medicalExamMapper.listAll(userId);
    }
    
    public MedicalExam getById(Long id, Long userId) {
        return medicalExamMapper.getById(id, userId);
    }
    
    @Transactional
    public MedicalExam addExam(MedicalExam exam) {
        if (exam.getUserId() == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        if (exam.getTitle() == null || exam.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("标题不能为空");
        }
        if (exam.getExamDate() == null) {
            throw new IllegalArgumentException("体检日期不能为空");
        }
        medicalExamMapper.insert(exam);
        return exam;
    }
    
    @Transactional
    public MedicalExam updateExam(MedicalExam exam) {
        if (exam.getId() == null) {
            throw new IllegalArgumentException("ID不能为空");
        }
        if (exam.getUserId() == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        medicalExamMapper.update(exam);
        return exam;
    }
    
    @Transactional
    public void deleteExam(Long id, Long userId) {
        medicalExamMapper.delete(id, userId);
    }
}