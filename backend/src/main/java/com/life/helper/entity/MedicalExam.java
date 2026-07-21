package com.life.helper.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;

@Data
public class MedicalExam {
    
    private Long id;
    
    private Long userId;
    
    private String title;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate examDate;
    
    private String hospital;
    
    private String summary;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate followUpDate;
    
    private String filePath;
    
    private String fileName;
    
    private String fileType;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime createTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime updateTime;
}