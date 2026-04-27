package com.qiyeoa.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("attendance_appeal")
public class AttendanceAppeal extends BaseEntity {
    
    private Long userId;
    
    private LocalDate appealDate;
    
    private Integer appealType;
    
    private Long punchRecordId;
    
    private String reason;
    
    private String attachment;
    
    private Integer status;
    
    private Long approverId;
    
    private String approverName;
    
    private String approverComment;
}
