package com.life.helper.mapper;

import com.life.helper.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 分类管理Mapper接口
 */
@Mapper
public interface CategoryMapper {
    
    /**
     * 新增分类
     */
    int insert(Category category);
    
    /**
     * 修改分类
     */
    int update(Category category);
    
    /**
     * 删除分类（非系统默认）
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 根据ID查询分类
     */
    Category selectById(@Param("id") Long id);
    
    /**
     * 根据模块类型查询分类树（支持用户自定义）
     */
    List<Category> selectByModuleType(@Param("moduleType") String moduleType, @Param("userId") Long userId);
    
    /**
     * 查询一级分类（支持用户自定义）
     */
    List<Category> selectParentCategories(@Param("moduleType") String moduleType, @Param("userId") Long userId);
    
    /**
     * 查询二级分类（支持用户自定义）
     */
    List<Category> selectChildCategories(@Param("parentId") Long parentId, @Param("userId") Long userId);
    
    /**
     * 查询所有子分类ID
     */
    List<Long> selectChildIds(@Param("parentId") Long parentId);
    
    /**
     * 根据名称查询分类（支持用户自定义）
     */
    Category selectByName(@Param("moduleType") String moduleType, @Param("name") String name, @Param("userId") Long userId);
}
