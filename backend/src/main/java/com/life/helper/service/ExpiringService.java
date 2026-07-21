package com.life.helper.service;

import com.life.helper.entity.Expiring;
import java.util.List;
import java.util.Map;

public interface ExpiringService {
    
    Expiring addExpiring(Expiring expiring);
    
    Expiring updateExpiring(Expiring expiring);
    
    void deleteExpiring(Long id, Long userId);
    
    Expiring getExpiringById(Long id, Long userId);
    
    List<Expiring> listExpirings(Long categoryId, Long userId);
    
    List<Expiring> listExpiringSoon(Long userId);
    
    List<Expiring> listExpired(Long userId);
    
    Map<String, Object> getStats(Long userId);
    
    void deleteExpired(Long userId);
    
    int countUrgent(Integer days, Long userId);
}