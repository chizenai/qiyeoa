package com.qiyeoa.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qiyeoa.common.JwtUtils;
import com.qiyeoa.common.PageResult;
import com.qiyeoa.common.Result;
import com.qiyeoa.entity.Message;
import com.qiyeoa.entity.Notice;
import com.qiyeoa.entity.User;
import com.qiyeoa.mapper.MessageMapper;
import com.qiyeoa.mapper.NoticeMapper;
import com.qiyeoa.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/notice")
public class NoticeController {
    
    @Autowired
    private NoticeMapper noticeMapper;
    
    @Autowired
    private MessageMapper messageMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    @GetMapping("/list")
    public Result<PageResult<Notice>> getList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer level,
            @RequestParam(required = false) String keyword) {
        Page<Notice> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notice::getStatus, 1);
        
        if (type != null) {
            wrapper.eq(Notice::getNoticeType, type);
        }
        if (level != null) {
            wrapper.eq(Notice::getLevel, level);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Notice::getTitle, keyword);
        }
        
        wrapper.orderByDesc(Notice::getPublishTime);
        
        Page<Notice> result = noticeMapper.selectPage(pageParam, wrapper);
        
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent()));
    }
    
    @GetMapping("/home")
    public Result<List<Notice>> getHomeNotices() {
        List<Notice> list = noticeMapper.selectList(
            new LambdaQueryWrapper<Notice>()
                .eq(Notice::getStatus, 1)
                .eq(Notice::getNoticeType, 2)
                .orderByDesc(Notice::getPublishTime)
                .last("LIMIT 5")
        );
        return Result.success(list);
    }
    
    @GetMapping("/dept")
    public Result<List<Notice>> getDeptNotices(@RequestParam(required = false) Long deptId) {
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notice::getStatus, 1)
               .eq(Notice::getNoticeType, 1);
        
        if (deptId != null) {
            wrapper.eq(Notice::getDeptId, deptId);
        }
        
        wrapper.orderByDesc(Notice::getPublishTime)
               .last("LIMIT 10");
        
        List<Notice> list = noticeMapper.selectList(wrapper);
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result<Notice> getById(@PathVariable Long id) {
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) {
            return Result.error("公告不存在");
        }
        
        notice.setViewCount(notice.getViewCount() + 1);
        noticeMapper.updateById(notice);
        
        return Result.success(notice);
    }
    
    @Transactional
    @PostMapping
    public Result<Long> create(@RequestBody Notice notice,
                                @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        User user = userMapper.selectById(userId);
        
        notice.setPublisherId(userId);
        notice.setPublisherName(user.getName());
        notice.setStatus(0);
        notice.setViewCount(0);
        
        noticeMapper.insert(notice);
        
        return Result.success(notice.getId());
    }
    
    @Transactional
    @PostMapping("/publish/{id}")
    public Result<Void> publish(@PathVariable Long id,
                                 @RequestHeader("Authorization") String authorization) {
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) {
            return Result.error("公告不存在");
        }
        
        notice.setStatus(1);
        notice.setPublishTime(LocalDateTime.now());
        noticeMapper.updateById(notice);
        
        sendNoticeMessage(notice);
        
        return Result.success();
    }
    
    @Transactional
    @PostMapping("/withdraw/{id}")
    public Result<Void> withdraw(@PathVariable Long id) {
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) {
            return Result.error("公告不存在");
        }
        
        notice.setStatus(2);
        noticeMapper.updateById(notice);
        
        return Result.success();
    }
    
    private void sendNoticeMessage(Notice notice) {
        List<User> users = userMapper.selectList(
            new LambdaQueryWrapper<User>().eq(User::getStatus, 1)
        );
        
        for (User user : users) {
            if (notice.getDeptId() != null && notice.getDeptId() > 0) {
                if (!notice.getDeptId().equals(user.getDeptId())) {
                    continue;
                }
            }
            
            Message message = new Message();
            message.setUserId(user.getId());
            message.setSenderId(notice.getPublisherId());
            message.setSenderName(notice.getPublisherName());
            message.setMessageType(3);
            message.setTitle(notice.getTitle());
            message.setContent(notice.getContent().substring(0, Math.min(100, notice.getContent().length())));
            message.setBusinessType(notice.getNoticeType());
            message.setBusinessId(notice.getId());
            message.setIsRead(0);
            messageMapper.insert(message);
        }
    }
}
