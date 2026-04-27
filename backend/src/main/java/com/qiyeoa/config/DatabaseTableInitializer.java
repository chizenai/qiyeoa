package com.qiyeoa.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

@Component
public class DatabaseTableInitializer {
    
    private static final Logger logger = LoggerFactory.getLogger(DatabaseTableInitializer.class);
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @PostConstruct
    public void init() {
        logger.info("开始检查并初始化数据库表...");
        
        try {
            createCaptchaTable();
            createLoginFailTable();
            logger.info("数据库表初始化完成");
        } catch (Exception e) {
            logger.warn("数据库表初始化可能已存在: {}", e.getMessage());
        }
    }
    
    private void createCaptchaTable() {
        String sql = "CREATE TABLE IF NOT EXISTS `sys_captcha` (" +
                "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID'," +
                "`uuid` varchar(64) NOT NULL COMMENT '验证码唯一标识'," +
                "`code` varchar(10) NOT NULL COMMENT '验证码'," +
                "`expire_time` datetime NOT NULL COMMENT '过期时间'," +
                "`is_used` tinyint(1) DEFAULT 0 COMMENT '是否已使用 0:否 1:是'," +
                "`create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                "`update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'," +
                "`deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否'," +
                "PRIMARY KEY (`id`)," +
                "UNIQUE KEY `uk_uuid` (`uuid`)," +
                "KEY `idx_expire_time` (`expire_time`)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='验证码表'";
        
        jdbcTemplate.execute(sql);
        logger.info("验证码表 sys_captcha 已检查/创建");
    }
    
    private void createLoginFailTable() {
        String sql = "CREATE TABLE IF NOT EXISTS `sys_login_fail` (" +
                "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID'," +
                "`username` varchar(50) NOT NULL COMMENT '用户名'," +
                "`fail_count` int(11) DEFAULT 0 COMMENT '失败次数'," +
                "`last_fail_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '最后失败时间'," +
                "`need_captcha` tinyint(1) DEFAULT 0 COMMENT '是否需要验证码 0:否 1:是'," +
                "`expire_time` datetime DEFAULT NULL COMMENT '过期时间'," +
                "`create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                "`update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'," +
                "`deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否'," +
                "PRIMARY KEY (`id`)," +
                "UNIQUE KEY `uk_username` (`username`)," +
                "KEY `idx_expire_time` (`expire_time`)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录失败记录表'";
        
        jdbcTemplate.execute(sql);
        logger.info("登录失败记录表 sys_login_fail 已检查/创建");
    }
}
