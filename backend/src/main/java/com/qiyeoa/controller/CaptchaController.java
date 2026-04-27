package com.qiyeoa.controller;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.ShearCaptcha;
import cn.hutool.captcha.generator.RandomGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/captcha")
public class CaptchaController {
    
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    
    private static final String CAPTCHA_PREFIX = "captcha:";
    private static final long CAPTCHA_EXPIRE = 5;
    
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
        stringRedisTemplate.opsForValue().set(CAPTCHA_PREFIX + captchaUuid, code, CAPTCHA_EXPIRE, TimeUnit.MINUTES);
        
        response.setHeader("Cache-Control", "no-store, no-cache");
        response.setContentType("image/jpeg");
        response.setHeader("X-Captcha-Uuid", captchaUuid);
        
        ImageIO.write(captcha.getImage(), "jpeg", response.getOutputStream());
    }
    
    @GetMapping("/info")
    public Map<String, Object> getCaptchaInfo() {
        String uuid = UUID.randomUUID().toString().replace("-", "");
        
        Map<String, Object> result = new HashMap<>();
        result.put("uuid", uuid);
        result.put("imgUrl", "/api/captcha/generate?uuid=" + uuid);
        
        return result;
    }
}
