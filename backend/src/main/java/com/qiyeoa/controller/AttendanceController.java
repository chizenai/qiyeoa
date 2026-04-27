package com.qiyeoa.controller;

import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qiyeoa.common.JwtUtils;
import com.qiyeoa.common.PageResult;
import com.qiyeoa.common.Result;
import com.qiyeoa.entity.AttendanceAppeal;
import com.qiyeoa.entity.AttendancePunch;
import com.qiyeoa.entity.Message;
import com.qiyeoa.entity.User;
import com.qiyeoa.mapper.AttendanceAppealMapper;
import com.qiyeoa.mapper.AttendancePunchMapper;
import com.qiyeoa.mapper.MessageMapper;
import com.qiyeoa.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/attendance")
public class AttendanceController {
    
    @Autowired
    private AttendancePunchMapper attendancePunchMapper;
    
    @Autowired
    private AttendanceAppealMapper appealMapper;
    
    @Autowired
    private MessageMapper messageMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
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
        
        LocalDate now = LocalDate.now();
        if (year == null) {
            year = now.getYear();
        }
        if (month == null) {
            month = now.getMonthValue();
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
    
    @GetMapping("/statistics/detail")
    public Result<List<Map<String, Object>>> getStatisticsDetail(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        LocalDate now = LocalDate.now();
        if (year == null) {
            year = now.getYear();
        }
        if (month == null) {
            month = now.getMonthValue();
        }
        
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
        
        List<AttendancePunch> punches = attendancePunchMapper.selectList(
            new LambdaQueryWrapper<AttendancePunch>()
                .eq(AttendancePunch::getUserId, userId)
                .ge(AttendancePunch::getPunchDate, startDate)
                .le(AttendancePunch::getPunchDate, endDate)
                .orderByAsc(AttendancePunch::getPunchDate)
        );
        
        List<Map<String, Object>> result = new ArrayList<>();
        Map<LocalDate, List<AttendancePunch>> groupedByDate = new HashMap<>();
        
        for (AttendancePunch punch : punches) {
            groupedByDate.computeIfAbsent(punch.getPunchDate(), k -> new ArrayList<>()).add(punch);
        }
        
        for (Map.Entry<LocalDate, List<AttendancePunch>> entry : groupedByDate.entrySet()) {
            LocalDate date = entry.getKey();
            List<AttendancePunch> dayPunches = entry.getValue();
            
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date);
            dayData.put("weekDay", getWeekDay(date.getDayOfWeek().getValue()));
            
            AttendancePunch morningPunch = dayPunches.stream()
                .filter(p -> p.getPunchType() == 1)
                .findFirst()
                .orElse(null);
            AttendancePunch eveningPunch = dayPunches.stream()
                .filter(p -> p.getPunchType() == 2)
                .findFirst()
                .orElse(null);
            
            if (morningPunch != null) {
                Map<String, Object> morning = new HashMap<>();
                morning.put("time", morningPunch.getPunchTime().toLocalTime().format(timeFormatter));
                morning.put("status", morningPunch.getStatus());
                dayData.put("morningPunch", morning);
            }
            
            if (eveningPunch != null) {
                Map<String, Object> evening = new HashMap<>();
                evening.put("time", eveningPunch.getPunchTime().toLocalTime().format(timeFormatter));
                evening.put("status", eveningPunch.getStatus());
                dayData.put("eveningPunch", evening);
            }
            
            int status = 1;
            if (morningPunch != null && morningPunch.getStatus() == 2) {
                status = 2;
            } else if (eveningPunch != null && eveningPunch.getStatus() == 3) {
                status = 3;
            } else if (morningPunch == null && eveningPunch == null) {
                status = 4;
            }
            dayData.put("status", status);
            
            if (morningPunch != null && eveningPunch != null) {
                long hours = java.time.Duration.between(morningPunch.getPunchTime(), eveningPunch.getPunchTime()).toHours();
                dayData.put("workHours", hours);
            }
            
            result.add(dayData);
        }
        
        return Result.success(result);
    }
    
    @GetMapping("/appeal/list")
    public Result<PageResult<AttendanceAppeal>> getAppealList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status,
            @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        Page<AttendanceAppeal> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<AttendanceAppeal> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AttendanceAppeal::getUserId, userId);
        
        if (status != null) {
            wrapper.eq(AttendanceAppeal::getStatus, status);
        }
        
        wrapper.orderByDesc(AttendanceAppeal::getCreateTime);
        
        Page<AttendanceAppeal> result = appealMapper.selectPage(pageParam, wrapper);
        
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent()));
    }
    
    @PostMapping("/appeal")
    public Result<Long> createAppeal(@RequestBody AttendanceAppeal appeal,
                                       @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        appeal.setUserId(userId);
        appeal.setStatus(0);
        
        appealMapper.insert(appeal);
        
        sendAppealMessage(appeal);
        
        return Result.success(appeal.getId());
    }
    
    @PostMapping("/appeal/approve/{id}")
    public Result<Void> approveAppeal(@PathVariable Long id,
                                        @RequestBody Map<String, Object> params,
                                        @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        User user = userMapper.selectById(userId);
        
        AttendanceAppeal appeal = appealMapper.selectById(id);
        if (appeal == null) {
            return Result.error("申诉不存在");
        }
        
        Integer result = (Integer) params.get("result");
        String comment = (String) params.get("comment");
        
        appeal.setStatus(result);
        appeal.setApproverId(userId);
        appeal.setApproverName(user.getName());
        appeal.setApproverComment(comment);
        
        appealMapper.updateById(appeal);
        
        sendAppealResultMessage(appeal, result == 1 ? "已通过" : "已驳回");
        
        return Result.success();
    }
    
    @GetMapping("/export")
    public void exportReport(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestHeader("Authorization") String authorization,
            HttpServletResponse response) throws IOException {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        User user = userMapper.selectById(userId);
        
        LocalDate start = startDate != null ? LocalDate.parse(startDate) : LocalDate.now().withDayOfMonth(1);
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : LocalDate.now();
        
        List<AttendancePunch> punches = attendancePunchMapper.selectList(
            new LambdaQueryWrapper<AttendancePunch>()
                .eq(AttendancePunch::getUserId, userId)
                .ge(AttendancePunch::getPunchDate, start)
                .le(AttendancePunch::getPunchDate, end)
                .orderByAsc(AttendancePunch::getPunchDate)
        );
        
        List<Map<String, Object>> rows = new ArrayList<>();
        Map<LocalDate, List<AttendancePunch>> groupedByDate = new HashMap<>();
        
        for (AttendancePunch punch : punches) {
            groupedByDate.computeIfAbsent(punch.getPunchDate(), k -> new ArrayList<>()).add(punch);
        }
        
        for (Map.Entry<LocalDate, List<AttendancePunch>> entry : groupedByDate.entrySet()) {
            LocalDate date = entry.getKey();
            List<AttendancePunch> dayPunches = entry.getValue();
            
            AttendancePunch morningPunch = dayPunches.stream()
                .filter(p -> p.getPunchType() == 1)
                .findFirst()
                .orElse(null);
            AttendancePunch eveningPunch = dayPunches.stream()
                .filter(p -> p.getPunchType() == 2)
                .findFirst()
                .orElse(null);
            
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("日期", date.format(dateFormatter));
            row.put("星期", getWeekDay(date.getDayOfWeek().getValue()));
            row.put("上班打卡", morningPunch != null ? 
                morningPunch.getPunchTime().toLocalTime().format(timeFormatter) : "--:--");
            row.put("上班状态", getStatusText(morningPunch != null ? morningPunch.getStatus() : 0));
            row.put("下班打卡", eveningPunch != null ? 
                eveningPunch.getPunchTime().toLocalTime().format(timeFormatter) : "--:--");
            row.put("下班状态", getStatusText(eveningPunch != null ? eveningPunch.getStatus() : 0));
            
            if (morningPunch != null && eveningPunch != null) {
                long hours = java.time.Duration.between(morningPunch.getPunchTime(), eveningPunch.getPunchTime()).toHours();
                row.put("工时", hours + "小时");
            } else {
                row.put("工时", "--");
            }
            
            rows.add(row);
        }
        
        ExcelWriter writer = ExcelUtil.getWriter(true);
        writer.addHeaderAlias("日期", "日期");
        writer.addHeaderAlias("星期", "星期");
        writer.addHeaderAlias("上班打卡", "上班打卡");
        writer.addHeaderAlias("上班状态", "上班状态");
        writer.addHeaderAlias("下班打卡", "下班打卡");
        writer.addHeaderAlias("下班状态", "下班状态");
        writer.addHeaderAlias("工时", "工时");
        
        writer.write(rows, true);
        
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=utf-8");
        String fileName = URLEncoder.encode(
            user.getName() + "_考勤报表_" + start.format(dateFormatter) + "_" + end.format(dateFormatter),
            StandardCharsets.UTF_8
        );
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");
        
        writer.flush(response.getOutputStream(), true);
        writer.close();
    }
    
    private String getWeekDay(int day) {
        String[] weekdays = {"", "周一", "周二", "周三", "周四", "周五", "周六", "周日"};
        return weekdays[day];
    }
    
    private String getStatusText(int status) {
        switch (status) {
            case 1: return "正常";
            case 2: return "迟到";
            case 3: return "早退";
            default: return "未打卡";
        }
    }
    
    private void sendAppealMessage(AttendanceAppeal appeal) {
        List<User> managers = userMapper.selectList(
            new LambdaQueryWrapper<User>()
                .eq(User::getStatus, 1)
                .last("LIMIT 5")
        );
        
        for (User manager : managers) {
            Message message = new Message();
            message.setUserId(manager.getId());
            message.setSenderId(appeal.getUserId());
            message.setMessageType(1);
            message.setTitle("考勤申诉待处理");
            message.setContent("员工提交了考勤申诉，请及时处理。申诉类型：" + 
                (appeal.getAppealType() == 1 ? "迟到" : appeal.getAppealType() == 2 ? "早退" : "其他"));
            message.setBusinessType(appeal.getAppealType());
            message.setBusinessId(appeal.getId());
            message.setIsRead(0);
            messageMapper.insert(message);
        }
    }
    
    private void sendAppealResultMessage(AttendanceAppeal appeal, String result) {
        Message message = new Message();
        message.setUserId(appeal.getUserId());
        message.setSenderId(appeal.getApproverId());
        message.setMessageType(1);
        message.setTitle("考勤申诉结果通知");
        message.setContent("您的考勤申诉" + result + "，处理人：" + appeal.getApproverName());
        message.setBusinessType(appeal.getAppealType());
        message.setBusinessId(appeal.getId());
        message.setIsRead(0);
        messageMapper.insert(message);
    }
}
