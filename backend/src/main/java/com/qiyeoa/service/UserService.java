package com.qiyeoa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.qiyeoa.common.PageResult;
import com.qiyeoa.entity.User;

import java.util.List;

public interface UserService extends IService<User> {
    
    User getByUsername(String username);
    
    PageResult<User> getUserPage(Integer page, Integer size, String username, Long deptId, Integer status);
    
    boolean createUser(User user);
    
    boolean updateUser(User user);
    
    boolean deleteUser(Long id);
    
    boolean assignRoles(Long userId, List<Long> roleIds);
    
    boolean resetPassword(Long userId, String password);
    
    List<Long> getRoleIdsByUserId(Long userId);
    
    List<String> getPermissionsByUserId(Long userId);
}
