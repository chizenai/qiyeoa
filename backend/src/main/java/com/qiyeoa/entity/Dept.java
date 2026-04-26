package com.qiyeoa.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dept")
public class Dept extends BaseEntity {
    
    private String deptName;
    
    private Long parentId;
    
    private String ancestors;
    
    private Long leaderId;
    
    private String phone;
    
    private Integer sort;
    
    private Integer status;
    
    @TableField(exist = false)
    private String leaderName;
    
    @TableField(exist = false)
    private List<Dept> children;
}
