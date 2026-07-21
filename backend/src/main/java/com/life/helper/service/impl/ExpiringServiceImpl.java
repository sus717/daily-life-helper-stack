package com.life.helper.service.impl;

import com.life.helper.common.BusinessException;
import com.life.helper.entity.Expiring;
import com.life.helper.mapper.ExpiringMapper;
import com.life.helper.service.ExpiringService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ExpiringServiceImpl implements ExpiringService {

    @Autowired
    private ExpiringMapper expiringMapper;

    @Override
    public Expiring addExpiring(Expiring expiring) {
        if (expiring.getUserId() == null) {
            throw new BusinessException("用户ID不能为空");
        }
        if (expiring.getName() == null || expiring.getName().isEmpty()) {
            throw new BusinessException("物品名称不能为空");
        }
        if (expiring.getCategoryId() == null) {
            throw new BusinessException("分类不能为空");
        }
        if (expiring.getExpireDate() == null) {
            throw new BusinessException("过期日期不能为空");
        }
        expiringMapper.insert(expiring);
        return expiringMapper.selectById(expiring.getId(), expiring.getUserId());
    }

    @Override
    public Expiring updateExpiring(Expiring expiring) {
        if (expiring.getId() == null) {
            throw new BusinessException("ID不能为空");
        }
        if (expiring.getUserId() == null) {
            throw new BusinessException("用户ID不能为空");
        }
        Expiring existing = expiringMapper.selectById(expiring.getId(), expiring.getUserId());
        if (existing == null) {
            throw new BusinessException("物品不存在");
        }
        expiringMapper.update(expiring);
        return expiringMapper.selectById(expiring.getId(), expiring.getUserId());
    }

    @Override
    public void deleteExpiring(Long id, Long userId) {
        if (id == null) {
            throw new BusinessException("ID不能为空");
        }
        expiringMapper.deleteById(id, userId);
    }

    @Override
    public Expiring getExpiringById(Long id, Long userId) {
        Expiring expiring = expiringMapper.selectById(id, userId);
        if (expiring == null) {
            throw new BusinessException("物品不存在");
        }
        return expiring;
    }

    @Override
    public List<Expiring> listExpirings(Long categoryId, Long userId) {
        List<Expiring> list = expiringMapper.selectList(categoryId, userId);
        return list.stream().map(this::calculateRemainingDays).collect(Collectors.toList());
    }

    @Override
    public List<Expiring> listExpiringSoon(Long userId) {
        List<Expiring> list = expiringMapper.selectExpiringSoon(3, userId);
        return list.stream().map(this::calculateRemainingDays).collect(Collectors.toList());
    }

    @Override
    public List<Expiring> listExpired(Long userId) {
        List<Expiring> list = expiringMapper.selectExpired(userId);
        return list.stream().map(this::calculateRemainingDays).collect(Collectors.toList());
    }

    private Expiring calculateRemainingDays(Expiring expiring) {
        LocalDate today = LocalDate.now();
        LocalDate expireDate = expiring.getExpireDate();
        
        long days = ChronoUnit.DAYS.between(today, expireDate);
        expiring.setRemainingDays((int) days);
        expiring.setIsExpired(days < 0);
        
        if (days < 0) {
            expiring.setStatus("expired");
            expiring.setStatusText("已过期");
        } else if (days <= 3) {
            expiring.setStatus("expiring");
            expiring.setStatusText("临期");
        } else {
            expiring.setStatus("normal");
            expiring.setStatusText("正常");
        }
        
        return expiring;
    }

    @Override
    public Map<String, Object> getStats(Long userId) {
        return expiringMapper.selectStats(userId);
    }

    @Override
    public void deleteExpired(Long userId) {
        expiringMapper.deleteExpired(userId);
    }

    @Override
    public int countUrgent(Integer days, Long userId) {
        return expiringMapper.countUrgent(days, userId);
    }
}