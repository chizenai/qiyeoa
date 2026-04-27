package com.qiyeoa.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("approval_travel")
public class ApprovalTravel extends BaseEntity {
    
    private Long applicationId;
    
    private String destination;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    private BigDecimal travelDays;
    
    private String purpose;
    
    private String transportation;
    
    private BigDecimal advanceAmount;
    
    private String attachments;
}
