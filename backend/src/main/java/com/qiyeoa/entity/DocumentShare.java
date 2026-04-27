package com.qiyeoa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("document_share")
public class DocumentShare {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long documentId;
    
    private String documentName;
    
    private Long shareUserId;
    
    private String shareUserName;
    
    private Integer shareType;
    
    private String shareTargetIds;
    
    private String shareTargetNames;
    
    private LocalDateTime expireTime;
    
    private Integer downloadLimit;
    
    private Integer downloadCount;
    
    private String shareCode;
    
    private Integer status;
    
    private String shareUrl;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableLogic
    private Integer deleted;
}
