package com.qiyeoa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("knowledge_faq")
public class KnowledgeFAQ {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long categoryId;
    
    private String question;
    
    private String answer;
    
    private Integer sort;
    
    private Integer viewCount;
    
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
