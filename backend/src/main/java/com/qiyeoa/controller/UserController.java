package com.qiyeoa.controller;

import com.qiyeoa.common.PageResult;
import com.qiyeoa.common.Result;
import com.qiyeoa.entity.User;
import com.qiyeoa.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system/user")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/page")
    public Result<PageResult<User>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) Integer status) {
        PageResult<User> result = userService.getUserPage(page, size, username, deptId, status);
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }
    
    @PostMapping
    public Result<Void> create(@RequestBody User user) {
        User exist = userService.getByUsername(user.getUsername());
        if (exist != null) {
            return Result.error("用户名已存在");
        }
        userService.createUser(user);
        return Result.success();
    }
    
    @PutMapping
    public Result<Void> update(@RequestBody User user) {
        userService.updateUser(user);
        return Result.success();
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }
    
    @PutMapping("/reset-password")
    public Result<Void> resetPassword(@RequestParam Long userId, @RequestParam String password) {
        userService.resetPassword(userId, password);
        return Result.success();
    }
    
    @PutMapping("/status")
    public Result<Void> updateStatus(@RequestParam Long id, @RequestParam Integer status) {
        User user = new User();
        user.setId(id);
        user.setStatus(status);
        userService.updateById(user);
        return Result.success();
    }
    
    @GetMapping("/role-ids/{userId}")
    public Result<List<Long>> getRoleIdsByUserId(@PathVariable Long userId) {
        List<Long> roleIds = userService.getRoleIdsByUserId(userId);
        return Result.success(roleIds);
    }
    
    @PutMapping("/assign-roles")
    public Result<Void> assignRoles(@RequestParam Long userId, @RequestParam List<Long> roleIds) {
        userService.assignRoles(userId, roleIds);
        return Result.success();
    }
}
