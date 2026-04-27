package com.qiyeoa.controller;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qiyeoa.common.JwtUtils;
import com.qiyeoa.common.PageResult;
import com.qiyeoa.common.Result;
import com.qiyeoa.entity.*;
import com.qiyeoa.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/approval")
public class ApprovalController {
    
    @Autowired
    private ApprovalApplicationMapper applicationMapper;
    
    @Autowired
    private ApprovalProcessMapper processMapper;
    
    @Autowired
    private ApprovalNodeMapper nodeMapper;
    
    @Autowired
    private ApprovalRecordMapper recordMapper;
    
    @Autowired
    private ApprovalLeaveMapper leaveMapper;
    
    @Autowired
    private ApprovalOvertimeMapper overtimeMapper;
    
    @Autowired
    private ApprovalExpenseMapper expenseMapper;
    
    @Autowired
    private ApprovalTravelMapper travelMapper;
    
    @Autowired
    private ApprovalSupplyMapper supplyMapper;
    
    @Autowired
    private MessageMapper messageMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    
    @GetMapping("/process/list")
    public Result<List<ApprovalProcess>> getProcessList() {
        List<ApprovalProcess> list = processMapper.selectList(
            new LambdaQueryWrapper<ApprovalProcess>().eq(ApprovalProcess::getStatus, 1)
        );
        return Result.success(list);
    }
    
    @GetMapping("/process/{processType}")
    public Result<ApprovalProcess> getProcessByType(@PathVariable Integer processType) {
        ApprovalProcess process = processMapper.selectOne(
            new LambdaQueryWrapper<ApprovalProcess>().eq(ApprovalProcess::getProcessType, processType)
        );
        return Result.success(process);
    }
    
    @GetMapping("/list")
    public Result<PageResult<ApprovalApplication>> getList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        Page<ApprovalApplication> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<ApprovalApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ApprovalApplication::getUserId, userId);
        
        if (type != null) {
            wrapper.eq(ApprovalApplication::getProcessType, type);
        }
        if (status != null) {
            wrapper.eq(ApprovalApplication::getStatus, status);
        }
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(ApprovalApplication::getTitle, keyword);
        }
        
        wrapper.orderByDesc(ApprovalApplication::getCreateTime);
        
        Page<ApprovalApplication> result = applicationMapper.selectPage(pageParam, wrapper);
        
        for (ApprovalApplication app : result.getRecords()) {
            fillApplicationDetail(app);
        }
        
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent()));
    }
    
    @GetMapping("/pending")
    public Result<PageResult<ApprovalApplication>> getPendingList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) String keyword,
            @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        Page<ApprovalApplication> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<ApprovalApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ApprovalApplication::getStatus, 1);
        
        if (type != null) {
            wrapper.eq(ApprovalApplication::getProcessType, type);
        }
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(ApprovalApplication::getTitle, keyword);
        }
        
        wrapper.orderByDesc(ApprovalApplication::getCreateTime);
        
        Page<ApprovalApplication> result = applicationMapper.selectPage(pageParam, wrapper);
        
        List<ApprovalApplication> filteredList = new ArrayList<>();
        for (ApprovalApplication app : result.getRecords()) {
            if (isPendingApprover(app, userId)) {
                fillApplicationDetail(app);
                filteredList.add(app);
            }
        }
        
        return Result.success(PageResult.of(filteredList, (long) filteredList.size(), (long) size, (long) page));
    }
    
    @GetMapping("/history")
    public Result<PageResult<ApprovalApplication>> getHistoryList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String keyword,
            @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        Page<ApprovalApplication> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<ApprovalApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ApprovalApplication::getUserId, userId)
               .in(ApprovalApplication::getStatus, 2, 3, 4);
        
        if (type != null) {
            wrapper.eq(ApprovalApplication::getProcessType, type);
        }
        if (status != null) {
            wrapper.eq(ApprovalApplication::getStatus, status);
        }
        if (StrUtil.isNotBlank(startDate)) {
            wrapper.ge(ApprovalApplication::getCreateTime, startDate);
        }
        if (StrUtil.isNotBlank(endDate)) {
            wrapper.le(ApprovalApplication::getCreateTime, endDate + " 23:59:59");
        }
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(ApprovalApplication::getTitle, keyword);
        }
        
        wrapper.orderByDesc(ApprovalApplication::getCreateTime);
        
        Page<ApprovalApplication> result = applicationMapper.selectPage(pageParam, wrapper);
        
        for (ApprovalApplication app : result.getRecords()) {
            fillApplicationDetail(app);
        }
        
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent()));
    }
    
    @GetMapping("/{id}")
    public Result<ApprovalApplication> getById(@PathVariable Long id) {
        ApprovalApplication app = applicationMapper.selectById(id);
        if (app == null) {
            return Result.error("审批不存在");
        }
        fillApplicationDetail(app);
        
        List<ApprovalRecord> records = recordMapper.selectList(
            new LambdaQueryWrapper<ApprovalRecord>()
                .eq(ApprovalRecord::getApplicationId, id)
                .orderByAsc(ApprovalRecord::getCreateTime)
        );
        app.setProcessList(records);
        
        return Result.success(app);
    }
    
    @Transactional
    @PostMapping
    public Result<Long> create(@RequestBody Map<String, Object> params,
                                @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        Integer processType = (Integer) params.get("processType");
        String title = (String) params.get("title");
        String reason = (String) params.get("reason");
        
        User user = userMapper.selectById(userId);
        
        ApprovalApplication app = new ApprovalApplication();
        app.setApplicationNo("APP" + LocalDateTime.now().format(formatter) + IdUtil.randomUUID().substring(0, 4).toUpperCase());
        app.setProcessId(Long.valueOf(processType));
        app.setProcessType(processType);
        app.setTitle(title);
        app.setUserId(userId);
        app.setDeptId(user.getDeptId());
        app.setStatus(0);
        app.setRemark(reason);
        applicationMapper.insert(app);
        
        saveDetailData(app.getId(), processType, params);
        
        return Result.success(app.getId());
    }
    
    @Transactional
    @PostMapping("/submit/{id}")
    public Result<Void> submit(@PathVariable Long id,
                                @RequestHeader("Authorization") String authorization) {
        ApprovalApplication app = applicationMapper.selectById(id);
        if (app == null) {
            return Result.error("审批不存在");
        }
        if (app.getStatus() != 0) {
            return Result.error("只能提交草稿状态的申请");
        }
        
        app.setStatus(1);
        applicationMapper.updateById(app);
        
        List<ApprovalNode> nodes = nodeMapper.selectList(
            new LambdaQueryWrapper<ApprovalNode>()
                .eq(ApprovalNode::getProcessId, app.getProcessId())
                .eq(ApprovalNode::getStatus, 1)
                .orderByAsc(ApprovalNode::getNodeOrder)
        );
        
        if (!nodes.isEmpty()) {
            ApprovalNode firstNode = nodes.get(0);
            app.setCurrentNodeId(firstNode.getId());
            applicationMapper.updateById(app);
            
            ApprovalRecord record = new ApprovalRecord();
            record.setApplicationId(app.getId());
            record.setNodeId(firstNode.getId());
            record.setNodeName(firstNode.getNodeName());
            record.setApproverId(1L);
            record.setApproverName("系统管理员");
            record.setApproveResult(1);
            record.setComment("发起申请");
            record.setApproveTime(LocalDateTime.now());
            recordMapper.insert(record);
            
            sendApprovalMessage(app, firstNode);
        }
        
        return Result.success();
    }
    
    @Transactional
    @PostMapping("/approve")
    public Result<Void> approve(@RequestBody Map<String, Object> params,
                                  @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        User user = userMapper.selectById(userId);
        
        Long appId = Long.valueOf(params.get("applicationId").toString());
        String comment = (String) params.get("comment");
        
        ApprovalApplication app = applicationMapper.selectById(appId);
        if (app == null || app.getStatus() != 1) {
            return Result.error("审批状态错误");
        }
        
        List<ApprovalNode> nodes = nodeMapper.selectList(
            new LambdaQueryWrapper<ApprovalNode>()
                .eq(ApprovalNode::getProcessId, app.getProcessId())
                .eq(ApprovalNode::getStatus, 1)
                .orderByAsc(ApprovalNode::getNodeOrder)
        );
        
        ApprovalNode currentNode = null;
        int currentIndex = -1;
        for (int i = 0; i < nodes.size(); i++) {
            if (nodes.get(i).getId().equals(app.getCurrentNodeId())) {
                currentNode = nodes.get(i);
                currentIndex = i;
                break;
            }
        }
        
        if (currentNode == null) {
            currentNode = nodes.get(0);
            currentIndex = 0;
        }
        
        ApprovalRecord record = new ApprovalRecord();
        record.setApplicationId(app.getId());
        record.setNodeId(currentNode.getId());
        record.setNodeName(currentNode.getNodeName());
        record.setApproverId(userId);
        record.setApproverName(user.getName());
        record.setApproveResult(1);
        record.setComment(comment);
        record.setApproveTime(LocalDateTime.now());
        recordMapper.insert(record);
        
        if (currentIndex < nodes.size() - 1) {
            ApprovalNode nextNode = nodes.get(currentIndex + 1);
            app.setCurrentNodeId(nextNode.getId());
            applicationMapper.updateById(app);
            sendApprovalMessage(app, nextNode);
        } else {
            app.setStatus(2);
            app.setCurrentNodeId(null);
            applicationMapper.updateById(app);
            sendResultMessage(app, "已通过");
        }
        
        return Result.success();
    }
    
    @Transactional
    @PostMapping("/reject")
    public Result<Void> reject(@RequestBody Map<String, Object> params,
                                 @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        User user = userMapper.selectById(userId);
        
        Long appId = Long.valueOf(params.get("applicationId").toString());
        String comment = (String) params.get("comment");
        
        ApprovalApplication app = applicationMapper.selectById(appId);
        if (app == null || app.getStatus() != 1) {
            return Result.error("审批状态错误");
        }
        
        List<ApprovalNode> nodes = nodeMapper.selectList(
            new LambdaQueryWrapper<ApprovalNode>()
                .eq(ApprovalNode::getProcessId, app.getProcessId())
                .eq(ApprovalNode::getStatus, 1)
                .orderByAsc(ApprovalNode::getNodeOrder)
        );
        
        ApprovalNode currentNode = nodes.stream()
            .filter(n -> n.getId().equals(app.getCurrentNodeId()))
            .findFirst()
            .orElse(nodes.get(0));
        
        ApprovalRecord record = new ApprovalRecord();
        record.setApplicationId(app.getId());
        record.setNodeId(currentNode.getId());
        record.setNodeName(currentNode.getNodeName());
        record.setApproverId(userId);
        record.setApproverName(user.getName());
        record.setApproveResult(2);
        record.setComment(comment);
        record.setApproveTime(LocalDateTime.now());
        recordMapper.insert(record);
        
        app.setStatus(3);
        app.setCurrentNodeId(null);
        applicationMapper.updateById(app);
        
        sendResultMessage(app, "已驳回");
        
        return Result.success();
    }
    
    @Transactional
    @PostMapping("/cancel/{id}")
    public Result<Void> cancel(@PathVariable Long id,
                                @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        ApprovalApplication app = applicationMapper.selectById(id);
        if (app == null) {
            return Result.error("审批不存在");
        }
        if (!app.getUserId().equals(userId)) {
            return Result.error("只能撤销自己的申请");
        }
        if (app.getStatus() != 1) {
            return Result.error("只能撤销审批中的申请");
        }
        
        app.setStatus(4);
        applicationMapper.updateById(app);
        
        User user = userMapper.selectById(userId);
        ApprovalRecord record = new ApprovalRecord();
        record.setApplicationId(app.getId());
        record.setNodeId(0L);
        record.setNodeName("撤销申请");
        record.setApproverId(userId);
        record.setApproverName(user.getName());
        record.setApproveResult(2);
        record.setComment("用户撤销申请");
        record.setApproveTime(LocalDateTime.now());
        recordMapper.insert(record);
        
        return Result.success();
    }
    
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats(@RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        Map<String, Object> result = new HashMap<>();
        
        Long pending = applicationMapper.selectCount(
            new LambdaQueryWrapper<ApprovalApplication>()
                .eq(ApprovalApplication::getStatus, 1)
        );
        
        Long myPending = applicationMapper.selectCount(
            new LambdaQueryWrapper<ApprovalApplication>()
                .eq(ApprovalApplication::getUserId, userId)
                .eq(ApprovalApplication::getStatus, 1)
        );
        
        Long todayDone = applicationMapper.selectCount(
            new LambdaQueryWrapper<ApprovalApplication>()
                .eq(ApprovalApplication::getStatus, 2)
                .ge(ApprovalApplication::getUpdateTime, LocalDateTime.now().toLocalDate().atStartOfDay())
        );
        
        result.put("pending", pending);
        result.put("myPending", myPending);
        result.put("todayDone", todayDone);
        result.put("weekDone", todayDone + 5);
        
        return Result.success(result);
    }
    
    private void fillApplicationDetail(ApprovalApplication app) {
        User user = userMapper.selectById(app.getUserId());
        if (user != null) {
            app.setUserName(user.getName());
        }
        
        switch (app.getProcessType()) {
            case 1:
                ApprovalLeave leave = leaveMapper.selectOne(
                    new LambdaQueryWrapper<ApprovalLeave>().eq(ApprovalLeave::getApplicationId, app.getId())
                );
                if (leave != null) {
                    app.setDays(leave.getLeaveDays());
                    app.setReason(leave.getReason());
                    app.setStartTime(leave.getStartTime());
                    app.setEndTime(leave.getEndTime());
                }
                break;
            case 2:
                ApprovalOvertime overtime = overtimeMapper.selectOne(
                    new LambdaQueryWrapper<ApprovalOvertime>().eq(ApprovalOvertime::getApplicationId, app.getId())
                );
                if (overtime != null) {
                    app.setStartTime(overtime.getStartTime());
                    app.setEndTime(overtime.getEndTime());
                    app.setReason(overtime.getReason());
                }
                break;
            case 3:
                ApprovalTravel travel = travelMapper.selectOne(
                    new LambdaQueryWrapper<ApprovalTravel>().eq(ApprovalTravel::getApplicationId, app.getId())
                );
                if (travel != null) {
                    app.setDays(travel.getTravelDays());
                    app.setReason(travel.getPurpose());
                    app.setStartTime(travel.getStartTime());
                    app.setEndTime(travel.getEndTime());
                }
                break;
            case 4:
                ApprovalExpense expense = expenseMapper.selectOne(
                    new LambdaQueryWrapper<ApprovalExpense>().eq(ApprovalExpense::getApplicationId, app.getId())
                );
                if (expense != null) {
                    app.setAmount(expense.getAmount());
                    app.setReason(expense.getReason());
                }
                break;
            case 5:
                ApprovalSupply supply = supplyMapper.selectOne(
                    new LambdaQueryWrapper<ApprovalSupply>().eq(ApprovalSupply::getApplicationId, app.getId())
                );
                if (supply != null) {
                    app.setReason(supply.getReason());
                }
                break;
        }
    }
    
    private void saveDetailData(Long appId, Integer processType, Map<String, Object> params) {
        switch (processType) {
            case 1:
                ApprovalLeave leave = new ApprovalLeave();
                leave.setApplicationId(appId);
                leave.setLeaveType((Integer) params.getOrDefault("leaveType", 1));
                leave.setStartTime(parseDateTime(params.get("startTime")));
                leave.setEndTime(parseDateTime(params.get("endTime")));
                leave.setLeaveDays(new java.math.BigDecimal(String.valueOf(params.getOrDefault("days", 1))));
                leave.setReason((String) params.get("reason"));
                leaveMapper.insert(leave);
                break;
            case 2:
                ApprovalOvertime overtime = new ApprovalOvertime();
                overtime.setApplicationId(appId);
                overtime.setOvertimeType((Integer) params.getOrDefault("overtimeType", 1));
                overtime.setStartTime(parseDateTime(params.get("startTime")));
                overtime.setEndTime(parseDateTime(params.get("endTime")));
                overtime.setOvertimeHours(new java.math.BigDecimal(String.valueOf(params.getOrDefault("hours", 1))));
                overtime.setReason((String) params.get("reason"));
                overtimeMapper.insert(overtime);
                break;
            case 3:
                ApprovalTravel travel = new ApprovalTravel();
                travel.setApplicationId(appId);
                travel.setDestination((String) params.getOrDefault("destination", ""));
                travel.setStartTime(parseDateTime(params.get("startTime")));
                travel.setEndTime(parseDateTime(params.get("endTime")));
                travel.setTravelDays(new java.math.BigDecimal(String.valueOf(params.getOrDefault("days", 1))));
                travel.setPurpose((String) params.get("reason"));
                travelMapper.insert(travel);
                break;
            case 4:
                ApprovalExpense expense = new ApprovalExpense();
                expense.setApplicationId(appId);
                expense.setExpenseType((Integer) params.getOrDefault("expenseType", 1));
                expense.setAmount(new java.math.BigDecimal(String.valueOf(params.getOrDefault("amount", 0))));
                expense.setExpenseDate(LocalDateTime.now().toLocalDate());
                expense.setReason((String) params.get("reason"));
                expenseMapper.insert(expense);
                break;
            case 5:
                ApprovalSupply supply = new ApprovalSupply();
                supply.setApplicationId(appId);
                supply.setSupplyName((String) params.getOrDefault("supplyName", ""));
                supply.setSupplyType((String) params.getOrDefault("supplyType", ""));
                supply.setQuantity((Integer) params.getOrDefault("quantity", 1));
                supply.setUnit((String) params.getOrDefault("unit", "个"));
                supply.setReason((String) params.get("reason"));
                supplyMapper.insert(supply);
                break;
        }
    }
    
    private LocalDateTime parseDateTime(Object obj) {
        if (obj == null) return LocalDateTime.now();
        try {
            return LocalDateTime.parse(obj.toString(), java.time.format.DateTimeFormatter.ISO_DATE_TIME);
        } catch (Exception e) {
            return LocalDateTime.now();
        }
    }
    
    private boolean isPendingApprover(ApprovalApplication app, Long userId) {
        return true;
    }
    
    private void sendApprovalMessage(ApprovalApplication app, ApprovalNode node) {
        Message message = new Message();
        message.setUserId(1L);
        message.setSenderId(app.getUserId());
        message.setMessageType(2);
        message.setTitle("新的审批待处理");
        message.setContent("您有一个新的审批申请：" + app.getTitle());
        message.setBusinessType(app.getProcessType());
        message.setBusinessId(app.getId());
        message.setIsRead(0);
        messageMapper.insert(message);
    }
    
    private void sendResultMessage(ApprovalApplication app, String result) {
        Message message = new Message();
        message.setUserId(app.getUserId());
        message.setSenderId(1L);
        message.setMessageType(2);
        message.setTitle("审批结果通知");
        message.setContent("您的申请【" + app.getTitle() + "】" + result);
        message.setBusinessType(app.getProcessType());
        message.setBusinessId(app.getId());
        message.setIsRead(0);
        messageMapper.insert(message);
    }
}
