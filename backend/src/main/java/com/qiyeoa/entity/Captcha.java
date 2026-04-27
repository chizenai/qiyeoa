package com.qiyeoa.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_captcha")
public class Captcha extends BaseEntity {
    
    private String uuid;
    
    private String code;
    
    private LocalDateTime expireTime;
    
    private Integer isUsed;
}
