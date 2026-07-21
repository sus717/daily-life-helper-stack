package com.life.helper.service;

import com.life.helper.entity.Category;
import java.util.List;

/**
 * 分类管理服务接口
 */
public interface CategoryService {
    
    /**
     * 新增分类（用户自定义）
     */
    Category addCategory(Category category, Long userId);
    
    /**
     * 修改分类
     */
    Category updateCategory(Category category, Long userId);
    
    /**
     * 删除分类（非系统默认）
     */
    void deleteCategory(Long id, Long userId);
    
    /**
     * 根据ID查询分类
     */
    Category getCategoryById(Long id);
    
    /**
     * 根据模块类型查询分类树（支持用户自定义）
     */
    List<Category> getCategoryTree(String moduleType, Long userId);
    
    /**
     * 查询一级分类（支持用户自定义）
     */
    List<Category> getParentCategories(String moduleType, Long userId);
    
    /**
     * 查询二级分类（支持用户自定义）
     */
    List<Category> getChildCategories(Long parentId, Long userId);
}
