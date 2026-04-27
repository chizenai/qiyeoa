package com.qiyeoa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("knowledge")
public class Knowledge {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long categoryId;
    
    private String title;
    
    private String summary;
    
    private String content;
    
    private String tags;
    
    private String attachments;
    
    private Long authorId;
    
    private String authorName;
    
    private Integer viewCount;
    
    private Integer likeCount;
    
    private Integer status;
    
    private Integer isTop;
    
    private Integer isFeatured;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
