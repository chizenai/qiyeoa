package com.qiyeoa.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("approval_supply")
public class ApprovalSupply extends BaseEntity {
    
    private Long applicationId;
    
    private String supplyName;
    
    private String supplyType;
    
    private Integer quantity;
    
    private String unit;
    
    private String reason;
    
    private String attachments;
}
