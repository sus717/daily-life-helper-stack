package com.life.helper.controller;

import com.life.helper.common.Result;
import com.life.helper.entity.Expiring;
import com.life.helper.service.ExpiringService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/expiring")
public class ExpiringController {

    @Autowired
    private ExpiringService expiringService;

    @PostMapping("/add")
    public Result<Expiring> addExpiring(@RequestBody Expiring expiring) {
        Expiring result = expiringService.addExpiring(expiring);
        return Result.success("新增成功", result);
    }

    @PutMapping("/update")
    public Result<Expiring> updateExpiring(@RequestBody Expiring expiring) {
        Expiring result = expiringService.updateExpiring(expiring);
        return Result.success("修改成功", result);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteExpiring(@PathVariable Long id, @RequestParam Long userId) {
        expiringService.deleteExpiring(id, userId);
        return Result.success("删除成功", null);
    }

    @GetMapping("/list")
    public Result<List<Expiring>> listExpirings(@RequestParam(required = false) Long categoryId, @RequestParam Long userId) {
        List<Expiring> list = expiringService.listExpirings(categoryId, userId);
        return Result.success(list);
    }

    @GetMapping("/soon")
    public Result<List<Expiring>> listExpiringSoon(@RequestParam Long userId) {
        List<Expiring> list = expiringService.listExpiringSoon(userId);
        return Result.success(list);
    }

    @GetMapping("/expired")
    public Result<List<Expiring>> listExpired(@RequestParam Long userId) {
        List<Expiring> list = expiringService.listExpired(userId);
        return Result.success(list);
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats(@RequestParam Long userId) {
        Map<String, Object> stats = expiringService.getStats(userId);
        return Result.success(stats);
    }

    @DeleteMapping("/expired")
    public Result<Void> deleteExpired(@RequestParam Long userId) {
        expiringService.deleteExpired(userId);
        return Result.success("已过期物品清除成功", null);
    }

    @GetMapping("/urgent-count")
    public Result<Integer> countUrgent(@RequestParam(defaultValue = "3") Integer days, @RequestParam Long userId) {
        int count = expiringService.countUrgent(days, userId);
        return Result.success(count);
    }
}