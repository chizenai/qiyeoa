package com.qiyeoa.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("approval_node")
public class ApprovalNode extends BaseEntity {
    
    private Long processId;
    
    private String nodeName;
    
    private Integer nodeOrder;
    
    private Integer approveType;
    
    private String approverIds;
    
    private Integer approveRule;
    
    private Integer status;
}
