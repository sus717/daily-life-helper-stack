package com.life.helper.service.impl;

import com.life.helper.common.BusinessException;
import com.life.helper.entity.Collect;
import com.life.helper.mapper.CollectMapper;
import com.life.helper.service.CollectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

/**
 * 生活收藏服务实现类 - 支持自定义分类
 */
@Service
public class CollectServiceImpl implements CollectService {

    @Autowired
    private CollectMapper collectMapper;

    @Override
    public Collect addCollect(Collect collect) {
        if (collect.getUserId() == null) {
            throw new BusinessException("用户ID不能为空");
        }
        if (collect.getTitle() == null || collect.getTitle().isEmpty()) {
            throw new BusinessException("标题不能为空");
        }
        collectMapper.insert(collect);
        return collectMapper.selectById(collect.getId(), collect.getUserId());
    }

    @Override
    public Collect updateCollect(Collect collect) {
        if (collect.getId() == null) {
            throw new BusinessException("ID不能为空");
        }
        if (collect.getUserId() == null) {
            throw new BusinessException("用户ID不能为空");
        }
        Collect existing = collectMapper.selectById(collect.getId(), collect.getUserId());
        if (existing == null) {
            throw new BusinessException("收藏不存在");
        }
        collectMapper.update(collect);
        return collectMapper.selectById(collect.getId(), collect.getUserId());
    }

    @Override
    public void deleteCollect(Long id, Long userId) {
        if (id == null) {
            throw new BusinessException("ID不能为空");
        }
        collectMapper.deleteById(id, userId);
    }

    @Override
    public Collect getCollectById(Long id, Long userId) {
        Collect collect = collectMapper.selectById(id, userId);
        if (collect == null) {
            throw new BusinessException("收藏不存在");
        }
        return collect;
    }

    @Override
    public List<Collect> listCollects(Long categoryId, Long userId, String keyword) {
        return collectMapper.selectList(categoryId, userId, keyword);
    }

    @Override
    public List<Collect> listAllCollects(Long userId) {
        return collectMapper.selectAll(userId);
    }

    @Override
    public List<Map<String, Object>> countByCategory(Long userId) {
        return collectMapper.countByCategory(userId);
    }

    @Override
    public void deleteBatch(List<Long> ids, Long userId) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("ID列表不能为空");
        }
        collectMapper.deleteBatch(ids, userId);
    }
}
