package com.qiyeoa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("sys_captcha")
public class Captcha implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String uuid;
    
    private String code;
    
    private LocalDateTime expireTime;
    
    private Integer isUsed;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
