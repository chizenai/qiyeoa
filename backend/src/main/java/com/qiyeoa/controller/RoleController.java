package com.qiyeoa.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qiyeoa.common.Result;
import com.qiyeoa.entity.Role;
import com.qiyeoa.mapper.RoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system/role")
public class RoleController {
    
    @Autowired
    private RoleMapper roleMapper;
    
    @GetMapping("/list")
    public Result<List<Role>> list(
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        if (roleName != null && !roleName.isEmpty()) {
            wrapper.like(Role::getRoleName, roleName);
        }
        if (status != null) {
            wrapper.eq(Role::getStatus, status);
        }
        wrapper.eq(Role::getDeleted, 0);
        List<Role> list = roleMapper.selectList(wrapper);
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result<Role> getById(@PathVariable Long id) {
        Role role = roleMapper.selectById(id);
        return Result.success(role);
    }
    
    @PostMapping
    public Result<Void> create(@RequestBody Role role) {
        role.setDeleted(0);
        roleMapper.insert(role);
        return Result.success();
    }
    
    @PutMapping
    public Result<Void> update(@RequestBody Role role) {
        roleMapper.updateById(role);
        return Result.success();
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Role role = new Role();
        role.setId(id);
        role.setDeleted(1);
        roleMapper.updateById(role);
        return Result.success();
    }
}
