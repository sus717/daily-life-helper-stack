package com.life.helper.controller;

import com.life.helper.common.Result;
import com.life.helper.entity.ShoppingItem;
import com.life.helper.service.ShoppingItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/shopping")
public class ShoppingItemController {

    @Autowired
    private ShoppingItemService shoppingItemService;

    @PostMapping("/add")
    public Result<ShoppingItem> add(@RequestBody ShoppingItem item) {
        item.setUserId(1);
        ShoppingItem result = shoppingItemService.save(item);
        return Result.success("添加成功", result);
    }

    @PutMapping("/update")
    public Result<ShoppingItem> update(@RequestBody ShoppingItem item) {
        ShoppingItem result = shoppingItemService.update(item);
        return Result.success("修改成功", result);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        shoppingItemService.delete(id);
        return Result.success("删除成功", null);
    }

    @GetMapping("/list")
    public Result<List<ShoppingItem>> list() {
        List<ShoppingItem> result = shoppingItemService.getAll(1);
        return Result.success(result);
    }

    @GetMapping("/category/{categoryId}")
    public Result<List<ShoppingItem>> listByCategory(@PathVariable Long categoryId) {
        List<ShoppingItem> result = shoppingItemService.getByCategory(1, categoryId);
        return Result.success(result);
    }

    @GetMapping("/checked")
    public Result<List<ShoppingItem>> listChecked() {
        List<ShoppingItem> result = shoppingItemService.getChecked(1);
        return Result.success(result);
    }

    @PutMapping("/check/{id}")
    public Result<Void> check(@PathVariable Long id, @RequestParam Integer checked) {
        shoppingItemService.updateChecked(id, checked);
        return Result.success("更新成功", null);
    }

    @PutMapping("/clear-checked")
    public Result<Void> clearChecked() {
        shoppingItemService.clearChecked(1);
        return Result.success("已清除选中状态", null);
    }
}