package com.qiyeoa.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("approval_expense")
public class ApprovalExpense extends BaseEntity {
    
    private Long applicationId;
    
    private Integer expenseType;
    
    private BigDecimal amount;
    
    private LocalDate expenseDate;
    
    private String reason;
    
    private String attachments;
}
