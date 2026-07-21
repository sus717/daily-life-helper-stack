package com.life.helper.entity;

import lombok.Data;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;

@Data
public class HealthCheckinItem {
    
    private Long id;
    
    private Integer userId;
    
    private String name;
    
    private String icon;
    
    private String color;
    
    private Integer sortOrder;
    
    private Integer isActive;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime createTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime updateTime;
}