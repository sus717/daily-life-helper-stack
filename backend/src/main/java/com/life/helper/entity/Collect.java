package com.life.helper.entity;

import lombok.Data;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;

@Data
public class Collect {
    
    private Long id;
    
    private Long userId;
    
    private String title;
    
    private String url;
    
    private String description;
    
    private Long categoryId;
    
    private String categoryName;
    
    private String source;
    
    private Integer isTop;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime createTime;
}
