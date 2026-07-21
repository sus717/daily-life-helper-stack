package com.life.helper.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;

@Data
public class Countdown {
    
    private Long id;
    
    private Long userId;
    
    private String name;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate targetDate;
    
    private String type;
    
    private String remark;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime createTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime updateTime;
}
