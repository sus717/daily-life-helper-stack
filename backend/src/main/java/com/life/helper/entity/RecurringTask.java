package com.life.helper.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;

@Data
public class RecurringTask {
    
    private Long id;
    
    private Long userId;
    
    private String name;
    
    private String period;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate nextDate;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate lastExecuted;
    
    private Integer isActive;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime createTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime updateTime;
}
