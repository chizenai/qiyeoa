package com.qiyeoa.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("approval_overtime")
public class ApprovalOvertime extends BaseEntity {
    
    private Long applicationId;
    
    private Integer overtimeType;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    private BigDecimal overtimeHours;
    
    private String reason;
    
    private String attachments;
}
