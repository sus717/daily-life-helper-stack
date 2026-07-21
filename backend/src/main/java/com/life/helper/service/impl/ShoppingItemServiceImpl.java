package com.life.helper.service.impl;

import com.life.helper.entity.ShoppingItem;
import com.life.helper.mapper.ShoppingItemMapper;
import com.life.helper.service.ShoppingItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ShoppingItemServiceImpl implements ShoppingItemService {

    @Autowired
    private ShoppingItemMapper shoppingItemMapper;

    @Override
    public ShoppingItem save(ShoppingItem item) {
        item.setCreateTime(LocalDateTime.now());
        item.setChecked(item.getChecked() == null ? 0 : item.getChecked());
        shoppingItemMapper.insert(item);
        return item;
    }

    @Override
    public ShoppingItem update(ShoppingItem item) {
        shoppingItemMapper.update(item);
        return item;
    }

    @Override
    public void delete(Long id) {
        shoppingItemMapper.delete(id);
    }

    @Override
    public List<ShoppingItem> getAll(Integer userId) {
        return shoppingItemMapper.selectAll(userId);
    }

    @Override
    public List<ShoppingItem> getByCategory(Integer userId, Long categoryId) {
        return shoppingItemMapper.selectByCategory(userId, categoryId);
    }

    @Override
    public List<ShoppingItem> getChecked(Integer userId) {
        return shoppingItemMapper.selectChecked(userId);
    }

    @Override
    public void updateChecked(Long id, Integer checked) {
        shoppingItemMapper.updateChecked(id, checked);
    }

    @Override
    public void clearChecked(Integer userId) {
        List<ShoppingItem> checkedItems = getChecked(userId);
        for (ShoppingItem item : checkedItems) {
            updateChecked(item.getId(), 0);
        }
    }
}