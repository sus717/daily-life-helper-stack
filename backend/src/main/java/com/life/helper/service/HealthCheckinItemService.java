package com.life.helper.service;

import com.life.helper.entity.HealthCheckinItem;
import java.util.List;

public interface HealthCheckinItemService {
    
    HealthCheckinItem save(HealthCheckinItem item);
    
    HealthCheckinItem update(HealthCheckinItem item);
    
    void delete(Long id);
    
    HealthCheckinItem getById(Long id);
    
    List<HealthCheckinItem> getByUserId(Integer userId);
    
    List<HealthCheckinItem> getActiveByUserId(Integer userId);
}