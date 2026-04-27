package com.qiyeoa.controller;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.ShearCaptcha;
import cn.hutool.captcha.generator.RandomGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/captcha")
public class CaptchaController {
    
    private static final Logger logger = LoggerFactory.getLogger(CaptchaController.class);
    
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    
    private static final String CAPTCHA_PREFIX = "captcha:";
    private static final long CAPTCHA_EXPIRE = 5;
    
    private final ConcurrentHashMap<String, String> fallbackCache = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> fallbackExpiry = new ConcurrentHashMap<>();
    
    @GetMapping("/generate")
    public void generateCaptcha(HttpServletResponse response,
                                @RequestParam(required = false) String uuid) throws IOException {
        String captchaUuid = uuid;
        if (captchaUuid == null || captchaUuid.trim().isEmpty()) {
            captchaUuid = UUID.randomUUID().toString().replace("-", "");
        }
        
        ShearCaptcha captcha = CaptchaUtil.createShearCaptcha(120, 40, 4, 4);
        RandomGenerator randomGenerator = new RandomGenerator("0123456789abcdefghijklmnopqrstuvwxyz", 4);
        captcha.setGenerator(randomGenerator);
        captcha.createCode();
        
        String code = captcha.getCode().toLowerCase();
        
        try {
            stringRedisTemplate.opsForValue().set(CAPTCHA_PREFIX + captchaUuid, code, CAPTCHA_EXPIRE, TimeUnit.MINUTES);
            logger.info("验证码已存储到 Redis: uuid={}, code={}", captchaUuid, code);
        } catch (Exception e) {
            logger.warn("Redis 不可用，使用内存存储验证码: {}", e.getMessage());
            fallbackCache.put(captchaUuid, code);
            fallbackExpiry.put(captchaUuid, System.currentTimeMillis() + CAPTCHA_EXPIRE * 60 * 1000);
        }
        
        response.setHeader("Cache-Control", "no-store, no-cache");
        response.setContentType("image/jpeg");
        response.setHeader("X-Captcha-Uuid", captchaUuid);
        
        ImageIO.write(captcha.getImage(), "jpeg", response.getOutputStream());
        response.getOutputStream().flush();
    }
    
    @GetMapping("/info")
    public Map<String, Object> getCaptchaInfo() {
        String uuid = UUID.randomUUID().toString().replace("-", "");
        
        Map<String, Object> result = new HashMap<>();
        result.put("uuid", uuid);
        result.put("imgUrl", "/api/captcha/generate?uuid=" + uuid);
        
        return result;
    }
    
    public String getCaptchaCode(String uuid) {
        String key = CAPTCHA_PREFIX + uuid;
        
        try {
            String code = stringRedisTemplate.opsForValue().get(key);
            if (code != null) {
                return code;
            }
        } catch (Exception e) {
            logger.warn("Redis 获取验证码失败，尝试从内存缓存获取: {}", e.getMessage());
        }
        
        String code = fallbackCache.get(uuid);
        if (code != null) {
            Long expiry = fallbackExpiry.get(uuid);
            if (expiry != null && expiry > System.currentTimeMillis()) {
                return code;
            } else {
                fallbackCache.remove(uuid);
                fallbackExpiry.remove(uuid);
            }
        }
        return null;
    }
    
    public void removeCaptcha(String uuid) {
        String key = CAPTCHA_PREFIX + uuid;
        
        try {
            stringRedisTemplate.delete(key);
        } catch (Exception e) {
            logger.warn("Redis 删除验证码失败: {}", e.getMessage());
        }
        
        fallbackCache.remove(uuid);
        fallbackExpiry.remove(uuid);
    }
}
