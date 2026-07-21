package com.life.helper.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 收支记账实体类 - 支持二级分类
 */
@Data
public class Bill {
    
    /** 主键ID */
    private Long id;
    
    /** 用户ID */
    private Long userId;
    
    /** 金额 */
    private BigDecimal money;
    
    /** 类型：收入/支出 */
    private String type;
    
    /** 分类ID（二级分类） */
    private Long categoryId;
    
    /** 备注 */
    private String remark;
    
    /** 记账时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime createTime;
    
    /** 一级分类名称（用于前端展示） */
    private String parentCategoryName;
    
    /** 二级分类名称（用于前端展示） */
    private String categoryName;
}
