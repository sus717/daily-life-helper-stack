package com.life.helper.entity;

import lombok.Data;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;

@Data
public class ShoppingItem {
    
    private Long id;
    
    private Integer userId;
    
    private String name;
    
    private Long categoryId;
    
    private Integer amount;
    
    private Integer price;
    
    private Integer checked;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime createTime;
}