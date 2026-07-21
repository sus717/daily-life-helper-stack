package com.life.helper.service;

import com.life.helper.entity.ShoppingItem;
import java.util.List;

public interface ShoppingItemService {
    
    ShoppingItem save(ShoppingItem item);
    
    ShoppingItem update(ShoppingItem item);
    
    void delete(Long id);
    
    List<ShoppingItem> getAll(Integer userId);
    
    List<ShoppingItem> getByCategory(Integer userId, Long categoryId);
    
    List<ShoppingItem> getChecked(Integer userId);
    
    void updateChecked(Long id, Integer checked);
    
    void clearChecked(Integer userId);
}