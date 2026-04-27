package com.qiyeoa.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("approval_process")
public class ApprovalProcess extends BaseEntity {
    
    private String processName;
    
    private String processCode;
    
    private Integer processType;
    
    private String description;
    
    private Integer status;
}
