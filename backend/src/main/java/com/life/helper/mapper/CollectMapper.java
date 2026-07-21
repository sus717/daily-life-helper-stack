package com.life.helper.mapper;

import com.life.helper.entity.Collect;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 生活收藏Mapper接口 - 支持自定义分类
 */
@Mapper
public interface CollectMapper {
    
    /**
     * 新增收藏
     */
    int insert(Collect collect);
    
    /**
     * 修改收藏
     */
    int update(Collect collect);
    
    /**
     * 删除收藏
     */
    int deleteById(@Param("id") Long id, @Param("userId") Long userId);
    
    /**
     * 根据ID查询收藏
     */
    Collect selectById(@Param("id") Long id, @Param("userId") Long userId);
    
    /**
     * 查询收藏列表（支持分类筛选和关键词搜索）
     */
    List<Collect> selectList(@Param("categoryId") Long categoryId, @Param("userId") Long userId, @Param("keyword") String keyword);
    
    /**
     * 查询所有收藏（包含分类名称）
     */
    List<Collect> selectAll(@Param("userId") Long userId);
    
    /**
     * 统计分类收藏数量
     */
    List<java.util.Map<String, Object>> countByCategory(@Param("userId") Long userId);
    
    /**
     * 删除分类下的所有收藏
     */
    int deleteByCategoryId(@Param("categoryId") Long categoryId, @Param("userId") Long userId);
    
    /**
     * 批量删除收藏
     */
    int deleteBatch(@Param("ids") List<Long> ids, @Param("userId") Long userId);
}
