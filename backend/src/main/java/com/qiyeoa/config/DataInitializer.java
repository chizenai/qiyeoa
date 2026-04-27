package com.qiyeoa.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qiyeoa.entity.User;
import com.qiyeoa.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataInitializer implements ApplicationRunner {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public void run(ApplicationArguments args) throws Exception {
        initAdminUser();
        initTestUser();
    }
    
    private void initAdminUser() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, "admin");
        User exist = userMapper.selectOne(wrapper);
        
        if (exist == null) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setName("系统管理员");
            admin.setPhone("13800138000");
            admin.setEmail("admin@company.com");
            admin.setDeptId(1L);
            admin.setPositionId(1L);
            admin.setStatus(1);
            admin.setSex(1);
            admin.setBirthday(LocalDate.of(1990, 1, 1));
            userMapper.insert(admin);
            System.out.println("========================================");
            System.out.println("  默认管理员用户已创建:");
            System.out.println("  用户名: admin");
            System.out.println("  密码: 123456");
            System.out.println("========================================");
        } else {
            System.out.println("========================================");
            System.out.println("  管理员用户已存在");
            System.out.println("  用户名: admin");
            System.out.println("  密码: 123456");
            System.out.println("========================================");
        }
    }
    
    private void initTestUser() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, "test");
        User exist = userMapper.selectOne(wrapper);
        
        if (exist == null) {
            User test = new User();
            test.setUsername("test");
            test.setPassword(passwordEncoder.encode("123456"));
            test.setName("测试员工");
            test.setPhone("13800138001");
            test.setEmail("test@company.com");
            test.setDeptId(2L);
            test.setPositionId(5L);
            test.setStatus(1);
            test.setSex(1);
            test.setBirthday(LocalDate.of(1995, 5, 15));
            userMapper.insert(test);
            System.out.println("========================================");
            System.out.println("  测试员工用户已创建:");
            System.out.println("  用户名: test");
            System.out.println("  密码: 123456");
            System.out.println("  姓名: 测试员工");
            System.out.println("  部门: 技术部");
            System.out.println("  岗位: 开发工程师");
            System.out.println("========================================");
        } else {
            System.out.println("========================================");
            System.out.println("  测试员工用户已存在");
            System.out.println("  用户名: test");
            System.out.println("  密码: 123456");
            System.out.println("========================================");
        }
    }
}
