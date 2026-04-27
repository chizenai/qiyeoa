package com.qiyeoa.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("approval_application")
public class ApprovalApplication extends BaseEntity {
    
    private String applicationNo;
    
    private Long processId;
    
    private Integer processType;
    
    private String title;
    
    private Long userId;
    
    private Long deptId;
    
    private Integer status;
    
    private Long currentNodeId;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    private String remark;
    
    @TableField(exist = false)
    private String userName;
    
    @TableField(exist = false)
    private String deptName;
    
    @TableField(exist = false)
    private String currentApprover;
    
    @TableField(exist = false)
    private BigDecimal days;
    
    @TableField(exist = false)
    private BigDecimal amount;
    
    @TableField(exist = false)
    private String reason;
    
    @TableField(exist = false)
    private List<ApprovalRecord> processList;
}
