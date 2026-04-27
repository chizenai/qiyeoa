package com.qiyeoa.controller;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.ShearCaptcha;
import cn.hutool.captcha.generator.RandomGenerator;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qiyeoa.common.Result;
import com.qiyeoa.entity.Captcha;
import com.qiyeoa.mapper.CaptchaMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/captcha")
public class CaptchaController {
    
    private static final Logger logger = LoggerFactory.getLogger(CaptchaController.class);
    
    @Autowired
    private CaptchaMapper captchaMapper;
    
    private static final long CAPTCHA_EXPIRE_MINUTES = 5;
    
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
        
        saveCaptcha(captchaUuid, code);
        
        logger.info("验证码已生成: uuid={}, code={}", captchaUuid, code);
        
        response.setHeader("Cache-Control", "no-store, no-cache");
        response.setContentType("image/jpeg");
        response.setHeader("X-Captcha-Uuid", captchaUuid);
        
        ImageIO.write(captcha.getImage(), "jpeg", response.getOutputStream());
        response.getOutputStream().flush();
    }
    
    @GetMapping("/generate-json")
    public Result<Map<String, Object>> generateCaptchaJson() {
        String captchaUuid = UUID.randomUUID().toString().replace("-", "");
        
        ShearCaptcha captcha = CaptchaUtil.createShearCaptcha(120, 40, 4, 4);
        RandomGenerator randomGenerator = new RandomGenerator("0123456789abcdefghijklmnopqrstuvwxyz", 4);
        captcha.setGenerator(randomGenerator);
        captcha.createCode();
        
        String code = captcha.getCode().toLowerCase();
        
        saveCaptcha(captchaUuid, code);
        
        logger.info("验证码已生成: uuid={}, code={}", captchaUuid, code);
        
        String base64Image = "";
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(captcha.getImage(), "jpeg", baos);
            byte[] imageBytes = baos.toByteArray();
            base64Image = Base64.getEncoder().encodeToString(imageBytes);
        } catch (Exception e) {
            logger.error("验证码图片转base64失败", e);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("uuid", captchaUuid);
        result.put("imgBase64", "data:image/jpeg;base64," + base64Image);
        
        return Result.success(result);
    }
    
    @GetMapping("/info")
    public Map<String, Object> getCaptchaInfo() {
        String uuid = UUID.randomUUID().toString().replace("-", "");
        
        Map<String, Object> result = new HashMap<>();
        result.put("uuid", uuid);
        result.put("imgUrl", "/api/captcha/generate?uuid=" + uuid);
        
        return result;
    }
    
    private void saveCaptcha(String uuid, String code) {
        LambdaQueryWrapper<Captcha> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Captcha::getUuid, uuid);
        Captcha exist = captchaMapper.selectOne(wrapper);
        
        LocalDateTime expireTime = LocalDateTime.now().plusMinutes(CAPTCHA_EXPIRE_MINUTES);
        
        if (exist != null) {
            exist.setCode(code);
            exist.setExpireTime(expireTime);
            exist.setIsUsed(0);
            captchaMapper.updateById(exist);
        } else {
            Captcha captcha = new Captcha();
            captcha.setUuid(uuid);
            captcha.setCode(code);
            captcha.setExpireTime(expireTime);
            captcha.setIsUsed(0);
            captchaMapper.insert(captcha);
        }
    }
    
    public String getCaptchaCode(String uuid) {
        LambdaQueryWrapper<Captcha> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Captcha::getUuid, uuid)
               .eq(Captcha::getIsUsed, 0)
               .gt(Captcha::getExpireTime, LocalDateTime.now());
        
        Captcha captcha = captchaMapper.selectOne(wrapper);
        
        if (captcha != null) {
            return captcha.getCode();
        }
        return null;
    }
    
    public void markCaptchaUsed(String uuid) {
        LambdaQueryWrapper<Captcha> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Captcha::getUuid, uuid);
        
        Captcha captcha = captchaMapper.selectOne(wrapper);
        if (captcha != null) {
            captcha.setIsUsed(1);
            captchaMapper.updateById(captcha);
        }
    }
}
