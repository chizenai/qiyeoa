package com.qiyeoa;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.qiyeoa.mapper")
public class QiyeOaApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(QiyeOaApplication.class, args);
    }
}
