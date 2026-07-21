package com.life.helper.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;

@Data
public class HealthCheckinRecord {
    
    private Long id;
    
    private Integer userId;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate checkinDate;
    
    private Long itemId;
    
    private String itemName;
    
    private Integer checked;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime createTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime updateTime;
}
