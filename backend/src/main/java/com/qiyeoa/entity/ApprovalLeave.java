package com.qiyeoa.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("approval_leave")
public class ApprovalLeave extends BaseEntity {
    
    private Long applicationId;
    
    private Integer leaveType;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    private BigDecimal leaveDays;
    
    private String reason;
    
    private String attachments;
}
