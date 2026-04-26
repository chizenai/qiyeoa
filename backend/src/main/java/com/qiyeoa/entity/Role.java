package com.qiyeoa.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role")
public class Role extends BaseEntity {
    
    private String roleName;
    
    private String roleCode;
    
    private String description;
    
    private Integer status;
    
    @TableField(exist = false)
    private List<Long> menuIds;
}
