package com.life.helper.controller;

import com.life.helper.common.Result;
import com.life.helper.entity.Collect;
import com.life.helper.service.CollectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * 生活收藏控制器 - 支持自定义分类
 * 接口前缀：/api/collect
 */
@RestController
@RequestMapping("/api/collect")
public class CollectController {

    @Autowired
    private CollectService collectService;

    /**
     * 新增收藏
     */
    @PostMapping("/add")
    public Result<Collect> addCollect(@RequestBody Collect collect) {
        Collect result = collectService.addCollect(collect);
        return Result.success("新增成功", result);
    }

    @PutMapping("/update")
    public Result<Collect> updateCollect(@RequestBody Collect collect) {
        Collect result = collectService.updateCollect(collect);
        return Result.success("修改成功", result);
    }

    /**
     * 删除收藏
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteCollect(@PathVariable Long id, @RequestParam Long userId) {
        collectService.deleteCollect(id, userId);
        return Result.success("删除成功", null);
    }

    /**
     * 查询收藏列表（支持分类筛选和关键词搜索）
     */
    @GetMapping("/list")
    public Result<List<Collect>> listCollects(@RequestParam(required = false) Long categoryId, @RequestParam(required = false) String keyword, @RequestParam Long userId) {
        List<Collect> list = collectService.listCollects(categoryId, userId, keyword);
        return Result.success(list);
    }

    /**
     * 查询所有收藏
     */
    @GetMapping("/all")
    public Result<List<Collect>> listAllCollects(@RequestParam Long userId) {
        List<Collect> list = collectService.listAllCollects(userId);
        return Result.success(list);
    }

    /**
     * 根据ID查询收藏
     */
    @GetMapping("/{id}")
    public Result<Collect> getCollectById(@PathVariable Long id, @RequestParam Long userId) {
        Collect collect = collectService.getCollectById(id, userId);
        return Result.success(collect);
    }

    /**
     * 按分类统计收藏数量
     */
    @GetMapping("/stats")
    public Result<List<Map<String, Object>>> countByCategory(@RequestParam Long userId) {
        List<Map<String, Object>> stats = collectService.countByCategory(userId);
        return Result.success(stats);
    }
    
    /**
     * 批量删除收藏
     */
    @DeleteMapping("/batch")
    public Result<Void> deleteBatch(@RequestBody List<Long> ids, @RequestParam Long userId) {
        collectService.deleteBatch(ids, userId);
        return Result.success("批量删除成功", null);
    }
    
    /**
     * 置顶收藏
     */
    @PutMapping("/top/{id}")
    public Result<Collect> topCollect(@PathVariable Long id, @RequestParam Long userId) {
        Collect collect = collectService.getCollectById(id, userId);
        collect.setIsTop(collect.getIsTop() == 1 ? 0 : 1);
        Collect result = collectService.updateCollect(collect);
        return Result.success(collect.getIsTop() == 1 ? "置顶成功" : "取消置顶成功", result);
    }
}
