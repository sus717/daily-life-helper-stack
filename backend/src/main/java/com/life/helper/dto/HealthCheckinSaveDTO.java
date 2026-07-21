package com.life.helper.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.life.helper.entity.HealthCheckinRecord;

@Data
public class HealthCheckinSaveDTO {
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate checkinDate;
    
    private List<HealthCheckinRecord> records;
}
