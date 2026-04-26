package com.qiyeoa.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class User extends BaseEntity {
    
    private String username;
    
    private String password;
    
    private String name;
    
    private String avatar;
    
    private String phone;
    
    private String email;
    
    private Long deptId;
    
    private Long positionId;
    
    private Integer status;
    
    private Integer sex;
    
    private LocalDate birthday;
    
    @TableField(exist = false)
    private String deptName;
    
    @TableField(exist = false)
    private String positionName;
    
    @TableField(exist = false)
    private List<Role> roles;
    
    @TableField(exist = false)
    private List<String> roleNames;
}
