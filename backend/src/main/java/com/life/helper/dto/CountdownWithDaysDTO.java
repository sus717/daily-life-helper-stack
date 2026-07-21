package com.life.helper.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CountdownWithDaysDTO {
    
    private Long id;
    private String name;
    private String targetDate;
    private String type;
    private String remark;
    private Long daysLeft;
}
