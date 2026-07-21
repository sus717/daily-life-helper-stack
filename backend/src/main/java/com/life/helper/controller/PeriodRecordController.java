package com.life.helper.controller;

import com.life.helper.common.Result;
import com.life.helper.entity.PeriodRecord;
import com.life.helper.service.PeriodRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/period")
public class PeriodRecordController {
    
    @Autowired
    private PeriodRecordService periodRecordService;
    
    @GetMapping("/list")
    public Result<List<PeriodRecord>> listRecords(@RequestParam Long userId) {
        List<PeriodRecord> list = periodRecordService.listAll(userId);
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result<PeriodRecord> getRecord(@PathVariable Long id, @RequestParam Long userId) {
        PeriodRecord record = periodRecordService.getById(id, userId);
        return Result.success(record);
    }
    
    @PostMapping("/add")
    public Result<PeriodRecord> addRecord(@RequestBody PeriodRecord record) {
        PeriodRecord result = periodRecordService.addRecord(record);
        return Result.success("新增成功", result);
    }
    
    @PutMapping("/update")
    public Result<PeriodRecord> updateRecord(@RequestBody PeriodRecord record) {
        PeriodRecord result = periodRecordService.updateRecord(record);
        return Result.success("修改成功", result);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteRecord(@PathVariable Long id, @RequestParam Long userId) {
        periodRecordService.deleteRecord(id, userId);
        return Result.success("删除成功", null);
    }
}