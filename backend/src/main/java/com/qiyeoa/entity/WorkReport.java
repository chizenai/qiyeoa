package com.qiyeoa.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("work_report")
public class WorkReport extends BaseEntity {
    
    private Integer reportType;
    
    private LocalDate reportDate;
    
    private LocalDate startDate;
    
    private LocalDate endDate;
    
    private Long userId;
    
    private Long deptId;
    
    private String title;
    
    private String content;
    
    private String plan;
    
    private String problem;
    
    private Long reviewerId;
    
    private String reviewerName;
    
    private String reviewComment;
    
    private LocalDateTime reviewTime;
    
    private Integer isArchived;
    
    private LocalDateTime archiveTime;
    
    @TableField(exist = false)
    private String userName;
    
    @TableField(exist = false)
    private String deptName;
}
