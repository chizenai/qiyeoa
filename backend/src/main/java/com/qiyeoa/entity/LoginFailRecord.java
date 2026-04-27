package com.qiyeoa.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_login_fail")
public class LoginFailRecord extends BaseEntity {
    
    private String username;
    
    private Integer failCount;
    
    private LocalDateTime lastFailTime;
    
    private Integer needCaptcha;
    
    private LocalDateTime expireTime;
}
