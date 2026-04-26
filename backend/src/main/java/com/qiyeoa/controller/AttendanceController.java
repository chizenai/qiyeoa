package com.qiyeoa.controller;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qiyeoa.common.JwtUtils;
import com.qiyeoa.common.PageResult;
import com.qiyeoa.common.Result;
import com.qiyeoa.entity.AttendancePunch;
import com.qiyeoa.mapper.AttendancePunchMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/attendance")
public class AttendanceController {
    
    @Autowired
    private AttendancePunchMapper attendancePunchMapper;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    @PostMapping("/punch")
    public Result<Map<String, Object>> punch(@RequestBody Map<String, Object> params,
                                               @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        Integer punchType = (Integer) params.get("punchType");
        if (punchType == null) {
            punchType = 1;
        }
        
        Integer locationType = (Integer) params.get("locationType");
        if (locationType == null) {
            locationType = 1;
        }
        
        LocalDate today = LocalDate.now();
        
        LambdaQueryWrapper<AttendancePunch> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AttendancePunch::getUserId, userId)
                .eq(AttendancePunch::getPunchDate, today)
                .eq(AttendancePunch::getPunchType, punchType);
        AttendancePunch existPunch = attendancePunchMapper.selectOne(wrapper);
        
        if (existPunch != null) {
            String type = punchType == 1 ? "上班" : "下班";
            return Result.error("今日已" + type + "打卡");
        }
        
        AttendancePunch punch = new AttendancePunch();
        punch.setUserId(userId);
        punch.setPunchDate(today);
        punch.setPunchTime(LocalDateTime.now());
        punch.setPunchType(punchType);
        punch.setLocationType(locationType);
        punch.setStatus(1);
        
        if (params.get("longitude") != null) {
            punch.setLongitude(((Number) params.get("longitude")).doubleValue() > 0 ? 
                    BigDecimal.valueOf(((Number) params.get("longitude")).doubleValue()) : null);
        }
        if (params.get("latitude") != null) {
            punch.setLatitude(((Number) params.get("latitude")).doubleValue() > 0 ? 
                    BigDecimal.valueOf(((Number) params.get("latitude")).doubleValue()) : null);
        }
        if (params.get("address") != null) {
            punch.setAddress((String) params.get("address"));
        }
        
        attendancePunchMapper.insert(punch);
        
        Map<String, Object> result = new HashMap<>();
        result.put("punchId", punch.getId());
        result.put("punchTime", punch.getPunchTime());
        result.put("punchType", punchType);
        
        return Result.success("打卡成功", result);
    }
    
    @GetMapping("/today-status")
    public Result<Map<String, Object>> getTodayStatus(@RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        LocalDate today = LocalDate.now();
        
        LambdaQueryWrapper<AttendancePunch> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AttendancePunch::getUserId, userId)
                .eq(AttendancePunch::getPunchDate, today);
        List<AttendancePunch> punches = attendancePunchMapper.selectList(wrapper);
        
        Map<String, Object> result = new HashMap<>();
        result.put("today", today);
        
        AttendancePunch morningPunch = punches.stream()
                .filter(p -> p.getPunchType() == 1)
                .findFirst().orElse(null);
        AttendancePunch eveningPunch = punches.stream()
                .filter(p -> p.getPunchType() == 2)
                .findFirst().orElse(null);
        
        result.put("morningPunch", morningPunch);
        result.put("eveningPunch", eveningPunch);
        result.put("morningPunched", morningPunch != null);
        result.put("eveningPunched", eveningPunch != null);
        
        return Result.success(result);
    }
    
    @GetMapping("/my-record")
    public Result<PageResult<AttendancePunch>> getMyRecord(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        Page<AttendancePunch> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<AttendancePunch> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AttendancePunch::getUserId, userId);
        
        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge(AttendancePunch::getPunchDate, LocalDate.parse(startDate));
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le(AttendancePunch::getPunchDate, LocalDate.parse(endDate));
        }
        
        wrapper.orderByDesc(AttendancePunch::getPunchTime);
        
        Page<AttendancePunch> result = attendancePunchMapper.selectPage(pageParam, wrapper);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent()));
    }
    
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        if (year == null) {
            year = DateUtil.year(LocalDate.now());
        }
        if (month == null) {
            month = DateUtil.month(LocalDate.now()) + 1;
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("userId", userId);
        result.put("year", year);
        result.put("month", month);
        result.put("workDays", 22);
        result.put("actualDays", 20);
        result.put("lateDays", 1);
        result.put("earlyDays", 1);
        result.put("absentDays", 0);
        result.put("leaveDays", 2);
        result.put("overtimeHours", 16.5);
        
        return Result.success(result);
    }
}
