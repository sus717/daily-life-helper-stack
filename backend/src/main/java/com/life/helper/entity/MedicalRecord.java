package com.life.helper.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;

@Data
public class MedicalRecord {
    
    private Long id;
    
    private Long userId;
    
    private String diagnosis;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate visitDate;
    
    private String hospital;
    
    private String doctor;
    
    private String treatment;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate followUpDate;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime createTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime updateTime;
}