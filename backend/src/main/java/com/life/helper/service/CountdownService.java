package com.life.helper.service;

import com.life.helper.entity.Countdown;
import com.life.helper.mapper.CountdownMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class CountdownService {
    
    @Autowired
    private CountdownMapper countdownMapper;
    
    public List<Countdown> listAll(Long userId) {
        return countdownMapper.listAll(userId);
    }
    
    public Countdown getById(Long id, Long userId) {
        return countdownMapper.getById(id, userId);
    }
    
    @Transactional
    public Countdown addCountdown(Countdown countdown) {
        if (countdown.getUserId() == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        if (countdown.getName() == null || countdown.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("事件名称不能为空");
        }
        if (countdown.getTargetDate() == null) {
            throw new IllegalArgumentException("目标日期不能为空");
        }
        if (countdown.getType() == null) {
            countdown.setType("custom");
        }
        countdownMapper.insert(countdown);
        return countdown;
    }
    
    @Transactional
    public Countdown updateCountdown(Countdown countdown) {
        if (countdown.getId() == null) {
            throw new IllegalArgumentException("ID不能为空");
        }
        if (countdown.getUserId() == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        countdownMapper.update(countdown);
        return countdown;
    }
    
    @Transactional
    public void deleteCountdown(Long id, Long userId) {
        countdownMapper.delete(id, userId);
    }
}
