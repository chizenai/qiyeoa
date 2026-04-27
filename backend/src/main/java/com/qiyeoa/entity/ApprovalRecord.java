package com.qiyeoa.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("approval_record")
public class ApprovalRecord extends BaseEntity {
    
    private Long applicationId;
    
    private Long nodeId;
    
    private String nodeName;
    
    private Long approverId;
    
    private String approverName;
    
    private LocalDateTime approveTime;
    
    private Integer approveResult;
    
    private String comment;
}
