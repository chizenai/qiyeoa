package com.qiyeoa.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qiyeoa.common.PageResult;
import com.qiyeoa.entity.User;
import com.qiyeoa.mapper.UserMapper;
import com.qiyeoa.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public User getByUsername(String username) {
        return this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .eq(User::getDeleted, 0));
    }
    
    @Override
    public PageResult<User> getUserPage(Integer page, Integer size, String username, Long deptId, Integer status) {
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        
        if (StrUtil.isNotBlank(username)) {
            wrapper.like(User::getUsername, username).or().like(User::getName, username);
        }
        if (deptId != null) {
            wrapper.eq(User::getDeptId, deptId);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.eq(User::getDeleted, 0).orderByDesc(User::getCreateTime);
        
        Page<User> result = this.page(pageParam, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
    
    @Override
    public boolean createUser(User user) {
        if (user.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        return this.save(user);
    }
    
    @Override
    public boolean updateUser(User user) {
        user.setPassword(null);
        return this.updateById(user);
    }
    
    @Override
    public boolean deleteUser(Long id) {
        User user = new User();
        user.setId(id);
        user.setDeleted(1);
        return this.updateById(user);
    }
    
    @Override
    public boolean assignRoles(Long userId, List<Long> roleIds) {
        return true;
    }
    
    @Override
    public boolean resetPassword(Long userId, String password) {
        User user = new User();
        user.setId(userId);
        user.setPassword(passwordEncoder.encode(password));
        return this.updateById(user);
    }
    
    @Override
    public List<Long> getRoleIdsByUserId(Long userId) {
        return baseMapper.selectRoleIdsByUserId(userId);
    }
    
    @Override
    public List<String> getPermissionsByUserId(Long userId) {
        return baseMapper.selectPermissionsByUserId(userId);
    }
}
