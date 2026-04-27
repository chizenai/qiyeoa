package com.qiyeoa.controller;

import cn.hutool.core.util.StrUtil;
import com.qiyeoa.common.JwtUtils;
import com.qiyeoa.common.Result;
import com.qiyeoa.entity.User;
import com.qiyeoa.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/auth")
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    
    private static final String LOGIN_FAIL_PREFIX = "login:fail:";
    private static final String CAPTCHA_PREFIX = "captcha:";
    private static final int LOGIN_FAIL_THRESHOLD = 3;
    private static final long LOGIN_FAIL_EXPIRE = 30;
    
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        String captchaCode = params.get("captchaCode");
        String captchaUuid = params.get("captchaUuid");
        
        if (StrUtil.isBlank(username) || StrUtil.isBlank(password)) {
            return Result.error("用户名或密码不能为空");
        }
        
        String failCountKey = LOGIN_FAIL_PREFIX + username;
        String failCountStr = stringRedisTemplate.opsForValue().get(failCountKey);
        int failCount = failCountStr != null ? Integer.parseInt(failCountStr) : 0;
        
        if (failCount >= LOGIN_FAIL_THRESHOLD) {
            if (StrUtil.isBlank(captchaCode) || StrUtil.isBlank(captchaUuid)) {
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("needCaptcha", true);
                errorResult.put("failCount", failCount);
                return Result.error(400, "请输入验证码", errorResult);
            }
            
            String storedCode = stringRedisTemplate.opsForValue().get(CAPTCHA_PREFIX + captchaUuid);
            if (storedCode == null || !storedCode.equalsIgnoreCase(captchaCode)) {
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("needCaptcha", true);
                errorResult.put("failCount", failCount);
                return Result.error(400, "验证码错误", errorResult);
            }
            
            stringRedisTemplate.delete(CAPTCHA_PREFIX + captchaUuid);
        }
        
        User user = userService.getByUsername(username);
        if (user == null) {
            incrementFailCount(failCountKey);
            return Result.error("用户不存在");
        }
        
        if (user.getStatus() == 0) {
            return Result.error("账号已被禁用");
        }
        
        if (!passwordEncoder.matches(password, user.getPassword())) {
            incrementFailCount(failCountKey);
            
            int currentFailCount = failCount + 1;
            if (currentFailCount >= LOGIN_FAIL_THRESHOLD) {
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("needCaptcha", true);
                errorResult.put("failCount", currentFailCount);
                return Result.error(400, "密码错误，已失败" + currentFailCount + "次，请输入验证码", errorResult);
            }
            
            return Result.error("密码错误，已失败" + currentFailCount + "次");
        }
        
        stringRedisTemplate.delete(failCountKey);
        
        String token = jwtUtils.generateToken(user.getId(), user.getUsername());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("name", user.getName());
        result.put("avatar", user.getAvatar());
        
        return Result.success("登录成功", result);
    }
    
    private void incrementFailCount(String key) {
        String current = stringRedisTemplate.opsForValue().get(key);
        int count = current != null ? Integer.parseInt(current) : 0;
        count++;
        stringRedisTemplate.opsForValue().set(key, String.valueOf(count), LOGIN_FAIL_EXPIRE, TimeUnit.MINUTES);
    }
    
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }
    
    @GetMapping("/info")
    public Result<Map<String, Object>> getUserInfo(@RequestHeader(value = "Authorization", required = false) String authorization) {
        if (StrUtil.isBlank(authorization)) {
            return Result.error(401, "未登录");
        }
        
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        String username = jwtUtils.getUsernameFromToken(token);
        
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error(401, "用户不存在");
        }
        
        List<Long> roleIds = userService.getRoleIdsByUserId(userId);
        List<String> permissions = userService.getPermissionsByUserId(userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("name", user.getName());
        result.put("avatar", user.getAvatar());
        result.put("phone", user.getPhone());
        result.put("email", user.getEmail());
        result.put("deptId", user.getDeptId());
        result.put("positionId", user.getPositionId());
        result.put("roleIds", roleIds);
        result.put("permissions", permissions);
        result.put("roles", roleIds);
        
        return Result.success(result);
    }
    
    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestBody Map<String, String> params,
                                        @RequestHeader(value = "Authorization") String authorization) {
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        
        if (StrUtil.isBlank(oldPassword) || StrUtil.isBlank(newPassword)) {
            return Result.error("密码不能为空");
        }
        
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return Result.error("原密码错误");
        }
        
        userService.resetPassword(userId, newPassword);
        
        return Result.success();
    }
}
