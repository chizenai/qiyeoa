package com.qiyeoa.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("message")
public class Message extends BaseEntity {
    
    private Long userId;
    
    private Long senderId;
    
    private String senderName;
    
    private Integer messageType;
    
    private String title;
    
    private String content;
    
    private Integer businessType;
    
    private Long businessId;
    
    private Integer isRead;
    
    private LocalDateTime readTime;
}
