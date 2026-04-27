package com.qiyeoa.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qiyeoa.common.JwtUtils;
import com.qiyeoa.common.PageResult;
import com.qiyeoa.common.Result;
import com.qiyeoa.entity.Message;
import com.qiyeoa.mapper.MessageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/message")
public class MessageController {
    
    @Autowired
    private MessageMapper messageMapper;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    @GetMapping("/list")
    public Result<PageResult<Message>> getList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer isRead,
            @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        Page<Message> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getUserId, userId);
        
        if (type != null) {
            wrapper.eq(Message::getMessageType, type);
        }
        if (isRead != null) {
            wrapper.eq(Message::getIsRead, isRead);
        }
        
        wrapper.orderByDesc(Message::getCreateTime);
        
        Page<Message> result = messageMapper.selectPage(pageParam, wrapper);
        
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent()));
    }
    
    @GetMapping("/unread-count")
    public Result<Map<String, Object>> getUnreadCount(@RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        Map<String, Object> result = new HashMap<>();
        
        Long total = messageMapper.selectCount(
            new LambdaQueryWrapper<Message>()
                .eq(Message::getUserId, userId)
                .eq(Message::getIsRead, 0)
        );
        
        Long systemCount = messageMapper.selectCount(
            new LambdaQueryWrapper<Message>()
                .eq(Message::getUserId, userId)
                .eq(Message::getIsRead, 0)
                .eq(Message::getMessageType, 1)
        );
        
        Long approvalCount = messageMapper.selectCount(
            new LambdaQueryWrapper<Message>()
                .eq(Message::getUserId, userId)
                .eq(Message::getIsRead, 0)
                .eq(Message::getMessageType, 2)
        );
        
        Long noticeCount = messageMapper.selectCount(
            new LambdaQueryWrapper<Message>()
                .eq(Message::getUserId, userId)
                .eq(Message::getIsRead, 0)
                .eq(Message::getMessageType, 3)
        );
        
        result.put("total", total);
        result.put("system", systemCount);
        result.put("approval", approvalCount);
        result.put("notice", noticeCount);
        
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    public Result<Message> getById(@PathVariable Long id) {
        Message message = messageMapper.selectById(id);
        if (message == null) {
            return Result.error("消息不存在");
        }
        return Result.success(message);
    }
    
    @Transactional
    @PostMapping("/read/{id}")
    public Result<Void> markAsRead(@PathVariable Long id,
                                     @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        Message message = messageMapper.selectById(id);
        if (message == null) {
            return Result.error("消息不存在");
        }
        if (!message.getUserId().equals(userId)) {
            return Result.error("无权限操作");
        }
        
        message.setIsRead(1);
        message.setReadTime(LocalDateTime.now());
        messageMapper.updateById(message);
        
        return Result.success();
    }
    
    @Transactional
    @PostMapping("/read-all")
    public Result<Void> markAllAsRead(@RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        Message update = new Message();
        update.setIsRead(1);
        update.setReadTime(LocalDateTime.now());
        
        messageMapper.update(update,
            new LambdaQueryWrapper<Message>()
                .eq(Message::getUserId, userId)
                .eq(Message::getIsRead, 0)
        );
        
        return Result.success();
    }
    
    @Transactional
    @PostMapping("/read-batch")
    public Result<Void> markBatchAsRead(@RequestBody List<Long> ids,
                                          @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        if (ids == null || ids.isEmpty()) {
            return Result.error("消息ID列表不能为空");
        }
        
        Message update = new Message();
        update.setIsRead(1);
        update.setReadTime(LocalDateTime.now());
        
        messageMapper.update(update,
            new LambdaUpdateWrapper<Message>()
                .eq(Message::getUserId, userId)
                .in(Message::getId, ids)
                .eq(Message::getIsRead, 0)
        );
        
        return Result.success();
    }
    
    @Transactional
    @DeleteMapping("/{id}")
    public Result<Void> deleteMessage(@PathVariable Long id,
                                        @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        Message message = messageMapper.selectById(id);
        if (message == null) {
            return Result.error("消息不存在");
        }
        if (!message.getUserId().equals(userId)) {
            return Result.error("无权限操作");
        }
        
        messageMapper.deleteById(id);
        
        return Result.success();
    }
    
    @Transactional
    @DeleteMapping("/batch")
    public Result<Void> deleteBatchMessages(@RequestBody List<Long> ids,
                                               @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        if (ids == null || ids.isEmpty()) {
            return Result.error("消息ID列表不能为空");
        }
        
        messageMapper.delete(
            new LambdaQueryWrapper<Message>()
                .eq(Message::getUserId, userId)
                .in(Message::getId, ids)
        );
        
        return Result.success();
    }
    
    @Transactional
    @DeleteMapping("/clear-read")
    public Result<Void> clearReadMessages(@RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        messageMapper.delete(
            new LambdaQueryWrapper<Message>()
                .eq(Message::getUserId, userId)
                .eq(Message::getIsRead, 1)
        );
        
        return Result.success();
    }
}
