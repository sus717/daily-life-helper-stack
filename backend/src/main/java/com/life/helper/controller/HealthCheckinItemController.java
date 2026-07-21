package com.life.helper.controller;

import com.life.helper.common.Result;
import com.life.helper.entity.HealthCheckinItem;
import com.life.helper.service.HealthCheckinItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/health/checkin/item")
public class HealthCheckinItemController {

    @Autowired
    private HealthCheckinItemService healthCheckinItemService;

    @PostMapping("/save")
    public Result<HealthCheckinItem> save(@RequestBody HealthCheckinItem item) {
        HealthCheckinItem result = healthCheckinItemService.save(item);
        return Result.success("保存成功", result);
    }

    @PutMapping("/update")
    public Result<HealthCheckinItem> update(@RequestBody HealthCheckinItem item) {
        HealthCheckinItem result = healthCheckinItemService.update(item);
        return Result.success("更新成功", result);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        healthCheckinItemService.delete(id);
        return Result.success("删除成功", null);
    }

    @GetMapping("/{id}")
    public Result<HealthCheckinItem> getById(@PathVariable Long id) {
        HealthCheckinItem result = healthCheckinItemService.getById(id);
        return Result.success(result);
    }

    @GetMapping("/list")
    public Result<List<HealthCheckinItem>> list() {
        List<HealthCheckinItem> result = healthCheckinItemService.getActiveByUserId(1);
        return Result.success(result);
    }

    @GetMapping("/all")
    public Result<List<HealthCheckinItem>> all() {
        List<HealthCheckinItem> result = healthCheckinItemService.getByUserId(1);
        return Result.success(result);
    }
}