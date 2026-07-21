package com.life.helper.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 临期物品实体类
 */
@Data
public class Expiring {
    
    /** 主键ID */
    private Long id;
    
    /** 用户ID */
    private Long userId;
    
    /** 物品名称 */
    private String name;
    
    /** 分类ID */
    private Long categoryId;
    
    /** 过期日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate expireDate;
    
    /** 备注 */
    private String remark;
    
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime createTime;
    
    /** 分类名称（用于前端展示） */
    private String categoryName;
    
    /** 剩余天数（用于前端展示） */
    private Integer remainingDays;
    
    /** 是否过期（用于前端展示） */
    private Boolean isExpired;
    
    /** 状态（normal/urgent/expiring/expired） */
    private String status;
    
    /** 状态文本（用于前端展示） */
    private String statusText;
}
