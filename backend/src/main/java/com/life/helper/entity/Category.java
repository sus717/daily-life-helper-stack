package com.life.helper.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 分类管理实体类
 */
@Data
public class Category {
    
    /** 主键ID */
    private Long id;
    
    /** 用户ID（NULL表示系统默认分类） */
    private Long userId;
    
    /** 所属模块：bill_income/bill_expense/collect/expiring */
    private String moduleType;
    
    /** 父分类ID，NULL表示一级分类 */
    private Long parentId;
    
    /** 分类名称 */
    private String name;
    
    /** 排序号 */
    private Integer sortOrder;
    
    /** 是否系统默认：1-是，0-用户自定义 */
    private Integer isSystem;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 父分类名称（用于前端展示） */
    private String parentName;
    
    /** 子分类列表（用于前端展示） */
    private java.util.List<Category> children;
}
