package com.qiyeoa.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("notice")
public class Notice extends BaseEntity {
    
    private String title;
    
    private String content;
    
    private Integer noticeType;
    
    private Long deptId;
    
    private Integer isPopup;
    
    private Integer level;
    
    private Long publisherId;
    
    private String publisherName;
    
    private LocalDateTime publishTime;
    
    private Integer status;
    
    private Integer viewCount;
    
    @TableField(exist = false)
    private String deptName;
}
