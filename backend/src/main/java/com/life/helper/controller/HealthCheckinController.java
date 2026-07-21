package com.life.helper.controller;

import com.life.helper.common.Result;
import com.life.helper.dto.HealthCheckinDTO;
import com.life.helper.dto.HealthCheckinSaveDTO;
import com.life.helper.service.HealthCheckinService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/health/checkin")
public class HealthCheckinController {

    @Autowired
    private HealthCheckinService healthCheckinService;

    @PostMapping("/save")
    public Result<Void> save(@RequestBody HealthCheckinSaveDTO saveDTO) {
        healthCheckinService.saveOrUpdateRecords(1, saveDTO.getCheckinDate(), saveDTO.getRecords());
        return Result.success("保存成功", null);
    }

    @GetMapping("/date/{date}")
    public Result<HealthCheckinDTO> getByDate(@PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        HealthCheckinDTO result = healthCheckinService.getByDate(1, date);
        return Result.success(result);
    }

    @GetMapping("/month/{year}/{month}")
    public Result<List<HealthCheckinDTO>> getByMonth(@PathVariable Integer year, @PathVariable Integer month) {
        List<HealthCheckinDTO> result = healthCheckinService.getByMonth(1, year, month);
        return Result.success(result);
    }

    @GetMapping("/recent/{days}")
    public Result<List<HealthCheckinDTO>> getRecentDays(@PathVariable Integer days) {
        List<HealthCheckinDTO> result = healthCheckinService.getRecentDays(1, days);
        return Result.success(result);
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> result = healthCheckinService.getStats(1);
        return Result.success(result);
    }
}
