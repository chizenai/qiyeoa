package com.qiyeoa.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("attendance_punch")
public class AttendancePunch extends BaseEntity {
    
    private Long userId;
    
    private LocalDate punchDate;
    
    private LocalDateTime punchTime;
    
    private Integer punchType;
    
    private Integer locationType;
    
    private BigDecimal longitude;
    
    private BigDecimal latitude;
    
    private String address;
    
    private Integer status;
}
