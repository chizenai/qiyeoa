package com.qiyeoa.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qiyeoa.common.JwtUtils;
import com.qiyeoa.common.PageResult;
import com.qiyeoa.common.Result;
import com.qiyeoa.entity.User;
import com.qiyeoa.entity.WorkReport;
import com.qiyeoa.mapper.UserMapper;
import com.qiyeoa.mapper.WorkReportMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/report")
public class WorkReportController {
    
    @Autowired
    private WorkReportMapper workReportMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    @GetMapping("/list")
    public Result<PageResult<WorkReport>> getList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        Page<WorkReport> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<WorkReport> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkReport::getUserId, userId);
        
        if (type != null) {
            wrapper.eq(WorkReport::getReportType, type);
        }
        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge(WorkReport::getReportDate, LocalDate.parse(startDate));
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le(WorkReport::getReportDate, LocalDate.parse(endDate));
        }
        
        wrapper.orderByDesc(WorkReport::getReportDate);
        
        Page<WorkReport> result = workReportMapper.selectPage(pageParam, wrapper);
        
        for (WorkReport report : result.getRecords()) {
            User user = userMapper.selectById(report.getUserId());
            if (user != null) {
                report.setUserName(user.getName());
            }
        }
        
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent()));
    }
    
    @GetMapping("/{id}")
    public Result<WorkReport> getById(@PathVariable Long id) {
        WorkReport report = workReportMapper.selectById(id);
        if (report == null) {
            return Result.error("报告不存在");
        }
        
        User user = userMapper.selectById(report.getUserId());
        if (user != null) {
            report.setUserName(user.getName());
        }
        
        return Result.success(report);
    }
    
    @Transactional
    @PostMapping
    public Result<Long> create(@RequestBody WorkReport report,
                                @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        User user = userMapper.selectById(userId);
        
        report.setUserId(userId);
        report.setDeptId(user.getDeptId());
        
        if (report.getReportDate() == null) {
            report.setReportDate(LocalDate.now());
        }
        
        if (report.getReportType() == 2) {
            LocalDate today = LocalDate.now();
            int dayOfWeek = today.getDayOfWeek().getValue();
            report.setStartDate(today.minusDays(dayOfWeek - 1));
            report.setEndDate(today.minusDays(dayOfWeek - 7));
        } else if (report.getReportType() == 3) {
            LocalDate today = LocalDate.now();
            report.setStartDate(today.withDayOfMonth(1));
            report.setEndDate(today.withDayOfMonth(today.lengthOfMonth()));
        }
        
        workReportMapper.insert(report);
        
        return Result.success(report.getId());
    }
    
    @Transactional
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id,
                                @RequestBody WorkReport report,
                                @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        WorkReport existing = workReportMapper.selectById(id);
        if (existing == null) {
            return Result.error("报告不存在");
        }
        if (!existing.getUserId().equals(userId)) {
            return Result.error("无权限修改");
        }
        
        report.setId(id);
        workReportMapper.updateById(report);
        
        return Result.success();
    }
    
    @Transactional
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id,
                                 @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        WorkReport existing = workReportMapper.selectById(id);
        if (existing == null) {
            return Result.error("报告不存在");
        }
        if (!existing.getUserId().equals(userId)) {
            return Result.error("无权限删除");
        }
        
        workReportMapper.deleteById(id);
        
        return Result.success();
    }
    
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats(@RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        Map<String, Object> result = new HashMap<>();
        
        LocalDate today = LocalDate.now();
        
        Long dailyCount = workReportMapper.selectCount(
            new LambdaQueryWrapper<WorkReport>()
                .eq(WorkReport::getUserId, userId)
                .eq(WorkReport::getReportType, 1)
                .eq(WorkReport::getReportDate, today)
        );
        
        LocalDate weekStart = today.minusDays(today.getDayOfWeek().getValue() - 1);
        LocalDate weekEnd = weekStart.plusDays(6);
        
        Long weeklyCount = workReportMapper.selectCount(
            new LambdaQueryWrapper<WorkReport>()
                .eq(WorkReport::getUserId, userId)
                .eq(WorkReport::getReportType, 2)
                .ge(WorkReport::getReportDate, weekStart)
                .le(WorkReport::getReportDate, weekEnd)
        );
        
        LocalDate monthStart = today.withDayOfMonth(1);
        LocalDate monthEnd = today.withDayOfMonth(today.lengthOfMonth());
        
        Long monthlyCount = workReportMapper.selectCount(
            new LambdaQueryWrapper<WorkReport>()
                .eq(WorkReport::getUserId, userId)
                .eq(WorkReport::getReportType, 3)
                .ge(WorkReport::getReportDate, monthStart)
                .le(WorkReport::getReportDate, monthEnd)
        );
        
        result.put("dailySubmitted", dailyCount > 0);
        result.put("weeklySubmitted", weeklyCount > 0);
        result.put("monthlySubmitted", monthlyCount > 0);
        
        return Result.success(result);
    }
}
