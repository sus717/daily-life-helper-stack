package com.life.helper.entity;

import lombok.Data;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 待办日程实体类 - 支持四象限
 */
@Data
public class Todo {
    
    /** 主键ID */
    private Long id;
    
    /** 用户ID */
    private Long userId;
    
    /** 待办内容 */
    private String content;
    
    /** 截止时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime deadline;
    
    /** 四象限：1-重要紧急，2-重要不紧急，3-紧急不重要，4-不重要不紧急 */
    private Integer quadrant;
    
    /** 是否完成：0-未完成，1-已完成 */
    private Integer isFinish;
    
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime createTime;
}