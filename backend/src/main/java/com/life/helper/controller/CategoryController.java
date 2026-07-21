package com.life.helper.controller;

import com.life.helper.common.Result;
import com.life.helper.entity.Category;
import com.life.helper.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 分类管理控制器
 * 接口前缀：/api/category
 */
@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 新增分类（用户自定义）
     */
    @PostMapping("/add")
    public Result<Category> addCategory(@RequestBody Category category, @RequestParam Long userId) {
        Category result = categoryService.addCategory(category, userId);
        return Result.success("新增成功", result);
    }

    /**
     * 修改分类
     */
    @PutMapping("/update")
    public Result<Category> updateCategory(@RequestBody Category category, @RequestParam Long userId) {
        Category result = categoryService.updateCategory(category, userId);
        return Result.success("修改成功", result);
    }

    /**
     * 删除分类（非系统默认）
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id, @RequestParam Long userId) {
        categoryService.deleteCategory(id, userId);
        return Result.success("删除成功", null);
    }

    /**
     * 根据模块类型查询分类树（支持用户自定义）
     */
    @GetMapping("/tree/{moduleType}")
    public Result<List<Category>> getCategoryTree(@PathVariable String moduleType, @RequestParam(required = false) Long userId) {
        List<Category> list = categoryService.getCategoryTree(moduleType, userId);
        return Result.success(list);
    }

    /**
     * 查询一级分类（支持用户自定义）
     */
    @GetMapping("/parent/{moduleType}")
    public Result<List<Category>> getParentCategories(@PathVariable String moduleType, @RequestParam(required = false) Long userId) {
        List<Category> list = categoryService.getParentCategories(moduleType, userId);
        return Result.success(list);
    }

    /**
     * 查询二级分类（支持用户自定义）
     */
    @GetMapping("/child/{parentId}")
    public Result<List<Category>> getChildCategories(@PathVariable Long parentId, @RequestParam(required = false) Long userId) {
        List<Category> list = categoryService.getChildCategories(parentId, userId);
        return Result.success(list);
    }
}
