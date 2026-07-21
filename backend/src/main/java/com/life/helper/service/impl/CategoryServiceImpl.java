package com.life.helper.service.impl;

import com.life.helper.common.BusinessException;
import com.life.helper.entity.Category;
import com.life.helper.mapper.CategoryMapper;
import com.life.helper.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 分类管理服务实现类
 */
@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public Category addCategory(Category category, Long userId) {
        if (category.getName() == null || category.getName().isEmpty()) {
            throw new BusinessException("分类名称不能为空");
        }
        if (category.getModuleType() == null || category.getModuleType().isEmpty()) {
            throw new BusinessException("模块类型不能为空");
        }
        category.setUserId(userId); // 设置用户ID
        category.setIsSystem(0); // 用户自定义
        category.setSortOrder(0);
        categoryMapper.insert(category);
        return category;
    }

    @Override
    public Category updateCategory(Category category, Long userId) {
        if (category.getId() == null) {
            throw new BusinessException("ID不能为空");
        }
        Category existing = categoryMapper.selectById(category.getId());
        if (existing == null) {
            throw new BusinessException("分类不存在");
        }
        if (existing.getUserId() != null && !existing.getUserId().equals(userId)) {
            throw new BusinessException("只能修改自己的分类");
        }
        categoryMapper.update(category);
        return categoryMapper.selectById(category.getId());
    }

    @Override
    public void deleteCategory(Long id, Long userId) {
        if (id == null) {
            throw new BusinessException("ID不能为空");
        }
        Category existing = categoryMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("分类不存在");
        }
        if (existing.getUserId() != null && !existing.getUserId().equals(userId)) {
            throw new BusinessException("只能删除自己的分类");
        }
        categoryMapper.deleteById(id);
    }

    @Override
    public Category getCategoryById(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        return category;
    }

    @Override
    public List<Category> getCategoryTree(String moduleType, Long userId) {
        List<Category> allCategories = categoryMapper.selectByModuleType(moduleType, userId);
        
        Map<Long, Category> parentMap = new HashMap<>();
        List<Category> result = new ArrayList<>();
        
        for (Category category : allCategories) {
            if (category.getParentId() == null || category.getParentId() == 0) {
                category.setChildren(new ArrayList<>());
                parentMap.put(category.getId(), category);
                result.add(category);
            }
        }
        
        for (Category category : allCategories) {
            if (category.getParentId() != null && category.getParentId() != 0) {
                Category parent = parentMap.get(category.getParentId());
                if (parent != null && parent.getChildren() != null) {
                    parent.getChildren().add(category);
                }
            }
        }
        
        return result;
    }

    @Override
    public List<Category> getParentCategories(String moduleType, Long userId) {
        return categoryMapper.selectParentCategories(moduleType, userId);
    }

    @Override
    public List<Category> getChildCategories(Long parentId, Long userId) {
        return categoryMapper.selectChildCategories(parentId, userId);
    }
}
