package com.life.helper.dto;

import lombok.Data;

@Data
public class RecurringTaskRequest {
    
    private Long id;
    
    private Long userId;
    
    private String name;
    
    private String period;
    
    private String nextDate;
    
    private Integer isActive;
}