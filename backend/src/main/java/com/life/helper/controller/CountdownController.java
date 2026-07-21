package com.life.helper.controller;

import com.life.helper.common.Result;
import com.life.helper.dto.CountdownWithDaysDTO;
import com.life.helper.entity.Countdown;
import com.life.helper.service.CountdownService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/countdown")
public class CountdownController {
    
    @Autowired
    private CountdownService countdownService;
    
    @GetMapping("/list")
    public Result<List<Countdown>> listCountdowns(@RequestParam Long userId) {
        List<Countdown> list = countdownService.listAll(userId);
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result<Countdown> getCountdown(@PathVariable Long id, @RequestParam Long userId) {
        Countdown countdown = countdownService.getById(id, userId);
        return Result.success(countdown);
    }
    
    @PostMapping("/add")
    public Result<Countdown> addCountdown(@RequestBody Countdown countdown) {
        Countdown result = countdownService.addCountdown(countdown);
        return Result.success("新增成功", result);
    }
    
    @PutMapping("/update")
    public Result<Countdown> updateCountdown(@RequestBody Countdown countdown) {
        Countdown result = countdownService.updateCountdown(countdown);
        return Result.success("修改成功", result);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteCountdown(@PathVariable Long id, @RequestParam Long userId) {
        countdownService.deleteCountdown(id, userId);
        return Result.success("删除成功", null);
    }
    
    @GetMapping("/list-with-days")
    public Result<List<CountdownWithDaysDTO>> listWithDaysLeft(@RequestParam Long userId) {
        List<Countdown> list = countdownService.listAll(userId);
        LocalDate today = LocalDate.now();
        List<CountdownWithDaysDTO> result = list.stream().map(c -> {
            long daysLeft = ChronoUnit.DAYS.between(today, c.getTargetDate());
            return new CountdownWithDaysDTO(
                c.getId(),
                c.getName(),
                c.getTargetDate().toString(),
                c.getType(),
                c.getRemark(),
                daysLeft
            );
        }).collect(Collectors.toList());
        return Result.success(result);
    }
}
