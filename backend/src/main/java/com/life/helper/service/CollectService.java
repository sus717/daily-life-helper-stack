package com.life.helper.service;

import com.life.helper.entity.Collect;
import java.util.List;
import java.util.Map;

/**
 * 生活收藏服务接口 - 支持自定义分类
 */
public interface CollectService {
    
    /**
     * 新增收藏
     */
    Collect addCollect(Collect collect);
    
    /**
     * 修改收藏
     */
    Collect updateCollect(Collect collect);
    
    /**
     * 删除收藏
     */
    void deleteCollect(Long id, Long userId);
    
    /**
     * 根据ID查询收藏
     */
    Collect getCollectById(Long id, Long userId);
    
    /**
     * 查询收藏列表（支持分类筛选和关键词搜索）
     */
    List<Collect> listCollects(Long categoryId, Long userId, String keyword);
    
    /**
     * 查询所有收藏
     */
    List<Collect> listAllCollects(Long userId);
    
    /**
     * 按分类统计收藏数量
     */
    List<Map<String, Object>> countByCategory(Long userId);
    
    /**
     * 批量删除收藏
     */
    void deleteBatch(List<Long> ids, Long userId);
}
