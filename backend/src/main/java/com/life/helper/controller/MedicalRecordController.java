package com.life.helper.controller;

import com.life.helper.common.Result;
import com.life.helper.entity.MedicalRecord;
import com.life.helper.service.MedicalRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/medical-record")
public class MedicalRecordController {
    
    @Autowired
    private MedicalRecordService medicalRecordService;
    
    @GetMapping("/list")
    public Result<List<MedicalRecord>> listRecords(@RequestParam Long userId) {
        List<MedicalRecord> list = medicalRecordService.listAll(userId);
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result<MedicalRecord> getRecord(@PathVariable Long id, @RequestParam Long userId) {
        MedicalRecord record = medicalRecordService.getById(id, userId);
        return Result.success(record);
    }
    
    @PostMapping("/add")
    public Result<MedicalRecord> addRecord(@RequestBody MedicalRecord record) {
        MedicalRecord result = medicalRecordService.addRecord(record);
        return Result.success("新增成功", result);
    }
    
    @PutMapping("/update")
    public Result<MedicalRecord> updateRecord(@RequestBody MedicalRecord record) {
        MedicalRecord result = medicalRecordService.updateRecord(record);
        return Result.success("修改成功", result);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteRecord(@PathVariable Long id, @RequestParam Long userId) {
        medicalRecordService.deleteRecord(id, userId);
        return Result.success("删除成功", null);
    }
}