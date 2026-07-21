package com.life.helper.mapper;

import com.life.helper.entity.ShoppingItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ShoppingItemMapper {
    
    void insert(ShoppingItem item);
    
    void update(ShoppingItem item);
    
    void updateChecked(@Param("id") Long id, @Param("checked") Integer checked);
    
    void delete(@Param("id") Long id);
    
    List<ShoppingItem> selectAll(@Param("userId") Integer userId);
    
    List<ShoppingItem> selectByCategory(@Param("userId") Integer userId, @Param("categoryId") Long categoryId);
    
    List<ShoppingItem> selectChecked(@Param("userId") Integer userId);
}