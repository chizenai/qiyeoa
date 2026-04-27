package com.qiyeoa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("document")
public class Document {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String fileName;
    
    private String originalName;
    
    private String fileType;
    
    private Long fileSize;
    
    private String filePath;
    
    private String fileExtension;
    
    private Long folderId;
    
    private Long ownerId;
    
    private String ownerName;
    
    private String tags;
    
    private String description;
    
    private Integer downloadCount;
    
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
