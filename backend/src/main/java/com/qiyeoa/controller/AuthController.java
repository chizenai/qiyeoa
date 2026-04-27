package com.qiyeoa.controller;

import cn.hutool.core.util.StrUtil;
import com.qiyeoa.common.JwtUtils;
import com.qiyeoa.common.Result;
import com.qiyeoa.entity.User;
import com.qiyeoa.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/auth")
public class AuthController {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    
    @Autowired
    private CaptchaController captchaController;
    
    private static final String LOGIN_FAIL_PREFIX = "login:fail:";
    private static final String CAPTCHA_PREFIX = "captcha:";
    private static final int LOGIN_FAIL_THRESHOLD = 3;
    private static final long LOGIN_FAIL_EXPIRE = 30;
    
    private final ConcurrentHashMap<String, String> localLoginFailCache = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> localLoginFailExpiry = new ConcurrentHashMap<>();
    
    @PostConstruct
    public void init() {
        logger.info("AuthController 初始化完成，支持 Redis 不可用时的内存缓存");
    }
    
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        String captchaCode = params.get("captchaCode");
        String captchaUuid = params.get("captchaUuid");
        
        logger.info("登录请求: username={}, captchaCode={}, captchaUuid={}", 
            username, 
            captchaCode != null ? "***" : null, 
            captchaUuid);
        
        if (StrUtil.isBlank(username) || StrUtil.isBlank(password)) {
            return Result.error("用户名或密码不能为空");
        }
        
        if (StrUtil.isNotBlank(captchaUuid)) {
            if (StrUtil.isBlank(captchaCode)) {
                return Result.error(400, "请输入验证码");
            }
            
            String storedCode = captchaController.getCaptchaCode(captchaUuid);
            logger.info("验证码检查: uuid={}, 输入={}, 存储={}", 
                captchaUuid, 
                captchaCode.toLowerCase(), 
                storedCode);
            
            if (storedCode == null) {
                return Result.error(400, "验证码已过期，请刷新");
            }
            
            if (!storedCode.equalsIgnoreCase(captchaCode)) {
                return Result.error(400, "验证码错误");
            }
            
            captchaController.removeCaptcha(captchaUuid);
            logger.info("验证码验证成功");
        }
        
        int failCount = getLoginFailCount(username);
        logger.info("登录失败次数: {}", failCount);
        
        User user = userService.getByUsername(username);
        if (user == null) {
            incrementLoginFailCount(username);
            return Result.error("用户不存在");
        }
        
        if (user.getStatus() == 0) {
            return Result.error("账号已被禁用");
        }
        
        if (!passwordEncoder.matches(password, user.getPassword())) {
            incrementLoginFailCount(username);
            
            int currentFailCount = failCount + 1;
            if (currentFailCount >= LOGIN_FAIL_THRESHOLD) {
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("needCaptcha", true);
                errorResult.put("failCount", currentFailCount);
                return Result.error(400, "密码错误，已失败" + currentFailCount + "次", errorResult);
            }
            
            return Result.error("密码错误，已失败" + currentFailCount + "次");
        }
        
        clearLoginFailCount(username);
        
        String token = jwtUtils.generateToken(user.getId(), user.getUsername());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("name", user.getName());
        result.put("avatar", user.getAvatar());
        
        logger.info("登录成功: userId={}, username={}", user.getId(), user.getUsername());
        
        return Result.success("登录成功", result);
    }
    
    private int getLoginFailCount(String username) {
        String key = LOGIN_FAIL_PREFIX + username;
        
        try {
            String countStr = stringRedisTemplate.opsForValue().get(key);
            if (countStr != null) {
                return Integer.parseInt(countStr);
            }
        } catch (Exception e) {
            logger.warn("Redis 获取登录失败次数失败，使用本地缓存: {}", e.getMessage());
        }
        
        String localCount = localLoginFailCache.get(username);
        if (localCount != null) {
            Long expiry = localLoginFailExpiry.get(username);
            if (expiry != null && expiry > System.currentTimeMillis()) {
                return Integer.parseInt(localCount);
            } else {
                localLoginFailCache.remove(username);
                localLoginFailExpiry.remove(username);
            }
        }
        return 0;
    }
    
    private void incrementLoginFailCount(String username) {
        String key = LOGIN_FAIL_PREFIX + username;
        
        try {
            String current = stringRedisTemplate.opsForValue().get(key);
            int count = current != null ? Integer.parseInt(current) : 0;
            count++;
            stringRedisTemplate.opsForValue().set(key, String.valueOf(count), LOGIN_FAIL_EXPIRE, TimeUnit.MINUTES);
            logger.info("Redis 存储登录失败次数: username={}, count={}", username, count);
        } catch (Exception e) {
            logger.warn("Redis 存储登录失败次数失败，使用本地缓存: {}", e.getMessage());
            
            String current = localLoginFailCache.get(username);
            int count = current != null ? Integer.parseInt(current) : 0;
            count++;
            localLoginFailCache.put(username, String.valueOf(count));
            localLoginFailExpiry.put(username, System.currentTimeMillis() + LOGIN_FAIL_EXPIRE * 60 * 1000);
            logger.info("本地缓存存储登录失败次数: username={}, count={}", username, count);
        }
    }
    
    private void clearLoginFailCount(String username) {
        String key = LOGIN_FAIL_PREFIX + username;
        
        try {
            stringRedisTemplate.delete(key);
        } catch (Exception e) {
            logger.warn("Redis 清除登录失败次数失败: {}", e.getMessage());
        }
        
        localLoginFailCache.remove(username);
        localLoginFailExpiry.remove(username);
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
