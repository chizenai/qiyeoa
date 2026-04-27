package com.qiyeoa.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qiyeoa.common.JwtUtils;
import com.qiyeoa.common.Result;
import com.qiyeoa.entity.LoginFailRecord;
import com.qiyeoa.entity.User;
import com.qiyeoa.mapper.LoginFailRecordMapper;
import com.qiyeoa.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.annotation.PostConstruct;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
    private CaptchaController captchaController;
    
    @Autowired
    private LoginFailRecordMapper loginFailRecordMapper;
    
    private static final int LOGIN_FAIL_THRESHOLD = 3;
    private static final long LOGIN_FAIL_EXPIRE_MINUTES = 30;
    
    @PostConstruct
    public void init() {
        logger.info("AuthController 初始化完成，使用 MySQL 存储登录失败记录");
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
        
        LoginFailRecord failRecord = getLoginFailRecord(username);
        boolean needCaptcha = failRecord != null && failRecord.getNeedCaptcha() == 1;
        
        logger.info("用户登录状态: username={}, needCaptcha={}, failCount={}", 
            username, needCaptcha, failRecord != null ? failRecord.getFailCount() : 0);
        
        if (needCaptcha) {
            if (StrUtil.isBlank(captchaCode) || StrUtil.isBlank(captchaUuid)) {
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("needCaptcha", true);
                errorResult.put("failCount", failRecord.getFailCount());
                return Result.error(400, "请输入验证码", errorResult);
            }
            
            String storedCode = captchaController.getCaptchaCode(captchaUuid);
            logger.info("验证码检查: uuid={}, 输入={}, 存储={}", 
                captchaUuid, 
                captchaCode != null ? captchaCode.toLowerCase() : null, 
                storedCode);
            
            if (storedCode == null) {
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("needCaptcha", true);
                errorResult.put("failCount", failRecord.getFailCount());
                return Result.error(400, "验证码已过期，请刷新", errorResult);
            }
            
            if (!storedCode.equalsIgnoreCase(captchaCode)) {
                incrementLoginFailCount(username);
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("needCaptcha", true);
                errorResult.put("failCount", failRecord.getFailCount() + 1);
                return Result.error(400, "验证码错误", errorResult);
            }
            
            captchaController.markCaptchaUsed(captchaUuid);
            logger.info("验证码验证成功");
        } else {
            if (StrUtil.isNotBlank(captchaCode) || StrUtil.isNotBlank(captchaUuid)) {
                logger.warn("用户提供了验证码但不需要: username={}", username);
            }
        }
        
        User user = userService.getByUsername(username);
        if (user == null) {
            incrementLoginFailCount(username);
            LoginFailRecord updatedRecord = getLoginFailRecord(username);
            if (updatedRecord != null && updatedRecord.getNeedCaptcha() == 1) {
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("needCaptcha", true);
                errorResult.put("failCount", updatedRecord.getFailCount());
                return Result.error(400, "用户不存在，已失败" + updatedRecord.getFailCount() + "次", errorResult);
            }
            return Result.error("用户不存在");
        }
        
        if (user.getStatus() == 0) {
            return Result.error("账号已被禁用");
        }
        
        if (!passwordEncoder.matches(password, user.getPassword())) {
            incrementLoginFailCount(username);
            LoginFailRecord updatedRecord = getLoginFailRecord(username);
            
            if (updatedRecord != null && updatedRecord.getNeedCaptcha() == 1) {
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("needCaptcha", true);
                errorResult.put("failCount", updatedRecord.getFailCount());
                return Result.error(400, "密码错误，已失败" + updatedRecord.getFailCount() + "次，请输入验证码", errorResult);
            }
            
            return Result.error("密码错误，已失败" + (updatedRecord != null ? updatedRecord.getFailCount() : 1) + "次");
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
    
    private LoginFailRecord getLoginFailRecord(String username) {
        LambdaQueryWrapper<LoginFailRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LoginFailRecord::getUsername, username);
        
        LoginFailRecord record = loginFailRecordMapper.selectOne(wrapper);
        
        if (record != null) {
            if (record.getExpireTime() != null && record.getExpireTime().isBefore(LocalDateTime.now())) {
                loginFailRecordMapper.deleteById(record.getId());
                return null;
            }
            return record;
        }
        return null;
    }
    
    private void incrementLoginFailCount(String username) {
        LambdaQueryWrapper<LoginFailRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LoginFailRecord::getUsername, username);
        
        LoginFailRecord record = loginFailRecordMapper.selectOne(wrapper);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expireTime = now.plusMinutes(LOGIN_FAIL_EXPIRE_MINUTES);
        
        if (record != null) {
            int newCount = record.getFailCount() + 1;
            record.setFailCount(newCount);
            record.setLastFailTime(now);
            record.setExpireTime(expireTime);
            
            if (newCount >= LOGIN_FAIL_THRESHOLD) {
                record.setNeedCaptcha(1);
            }
            
            loginFailRecordMapper.updateById(record);
            logger.info("登录失败次数更新: username={}, count={}, needCaptcha={}", 
                username, newCount, record.getNeedCaptcha());
        } else {
            record = new LoginFailRecord();
            record.setUsername(username);
            record.setFailCount(1);
            record.setLastFailTime(now);
            record.setNeedCaptcha(0);
            record.setExpireTime(expireTime);
            
            loginFailRecordMapper.insert(record);
            logger.info("登录失败记录创建: username={}, count=1, needCaptcha=0", username);
        }
    }
    
    private void clearLoginFailCount(String username) {
        LambdaQueryWrapper<LoginFailRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LoginFailRecord::getUsername, username);
        
        LoginFailRecord record = loginFailRecordMapper.selectOne(wrapper);
        if (record != null) {
            loginFailRecordMapper.deleteById(record.getId());
            logger.info("登录失败记录已清除: username={}", username);
        }
    }
    
    @GetMapping("/info")
    public Result<Map<String, Object>> getUserInfo(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Result.error(401, "未授权");
        }
        
        String token = authHeader.substring(7);
        try {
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
            
            logger.info("获取用户信息成功: userId={}, username={}", userId, username);
            return Result.success(result);
        } catch (Exception e) {
            logger.error("解析Token失败", e);
            return Result.error(401, "Token无效或已过期");
        }
    }
    
    @GetMapping("/check-captcha")
    public Result<Map<String, Object>> checkCaptcha(@RequestParam String username) {
        Map<String, Object> result = new HashMap<>();
        
        if (StrUtil.isBlank(username)) {
            result.put("needCaptcha", false);
            result.put("failCount", 0);
            return Result.success(result);
        }
        
        LoginFailRecord failRecord = getLoginFailRecord(username);
        boolean needCaptcha = failRecord != null && failRecord.getNeedCaptcha() == 1;
        int failCount = failRecord != null ? failRecord.getFailCount() : 0;
        
        result.put("needCaptcha", needCaptcha);
        result.put("failCount", failCount);
        
        logger.info("检查验证码状态: username={}, needCaptcha={}, failCount={}", 
            username, needCaptcha, failCount);
        
        return Result.success(result);
    }
    
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                String username = jwtUtils.getUsernameFromToken(token);
                logger.info("用户登出: username={}", username);
            } catch (Exception e) {
                logger.warn("登出时解析Token失败", e);
            }
        }
        return Result.success();
    }
}
