package com.life.helper.service.impl;

import com.life.helper.entity.HealthCheckinItem;
import com.life.helper.mapper.HealthCheckinItemMapper;
import com.life.helper.mapper.HealthCheckinRecordMapper;
import com.life.helper.service.HealthCheckinItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class HealthCheckinItemServiceImpl implements HealthCheckinItemService {

    @Autowired
    private HealthCheckinItemMapper healthCheckinItemMapper;

    @Autowired
    private HealthCheckinRecordMapper healthCheckinRecordMapper;

    @Override
    public HealthCheckinItem save(HealthCheckinItem item) {
        item.setUserId(1);
        item.setIsActive(item.getIsActive() == null ? 1 : item.getIsActive());
        healthCheckinItemMapper.insert(item);
        return healthCheckinItemMapper.selectById(item.getId());
    }

    @Override
    public HealthCheckinItem update(HealthCheckinItem item) {
        healthCheckinItemMapper.update(item);
        return healthCheckinItemMapper.selectById(item.getId());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        healthCheckinRecordMapper.deleteByItemId(id);
        healthCheckinItemMapper.delete(id);
    }

    @Override
    public HealthCheckinItem getById(Long id) {
        return healthCheckinItemMapper.selectById(id);
    }

    @Override
    public List<HealthCheckinItem> getByUserId(Integer userId) {
        return healthCheckinItemMapper.selectByUserId(userId);
    }

    @Override
    public List<HealthCheckinItem> getActiveByUserId(Integer userId) {
        return healthCheckinItemMapper.selectActiveByUserId(userId);
    }
}