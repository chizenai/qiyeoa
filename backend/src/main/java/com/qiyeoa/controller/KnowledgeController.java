package com.qiyeoa.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qiyeoa.common.JwtUtils;
import com.qiyeoa.common.PageResult;
import com.qiyeoa.common.Result;
import com.qiyeoa.entity.Knowledge;
import com.qiyeoa.entity.KnowledgeCategory;
import com.qiyeoa.entity.KnowledgeFAQ;
import com.qiyeoa.mapper.KnowledgeCategoryMapper;
import com.qiyeoa.mapper.KnowledgeFAQMapper;
import com.qiyeoa.mapper.KnowledgeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/knowledge")
public class KnowledgeController {
    
    @Autowired
    private KnowledgeMapper knowledgeMapper;
    
    @Autowired
    private KnowledgeCategoryMapper categoryMapper;
    
    @Autowired
    private KnowledgeFAQMapper faqMapper;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    @GetMapping("/category/list")
    public Result<List<KnowledgeCategory>> getCategoryList() {
        List<KnowledgeCategory> list = categoryMapper.selectList(
            new LambdaQueryWrapper<KnowledgeCategory>()
                .eq(KnowledgeCategory::getStatus, 1)
                .orderByAsc(KnowledgeCategory::getSort)
                .orderByAsc(KnowledgeCategory::getId)
        );
        return Result.success(list);
    }
    
    @PostMapping("/category")
    public Result<Void> createCategory(@RequestBody KnowledgeCategory category,
                                         @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        category.setCreateBy(userId);
        category.setStatus(1);
        category.setDeleted(0);
        categoryMapper.insert(category);
        
        return Result.success();
    }
    
    @PutMapping("/category/{id}")
    public Result<Void> updateCategory(@PathVariable Long id,
                                        @RequestBody KnowledgeCategory category,
                                        @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        KnowledgeCategory existing = categoryMapper.selectById(id);
        if (existing == null) {
            return Result.error("分类不存在");
        }
        
        category.setId(id);
        category.setUpdateBy(userId);
        categoryMapper.updateById(category);
        
        return Result.success();
    }
    
    @DeleteMapping("/category/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        Long count = knowledgeMapper.selectCount(
            new LambdaQueryWrapper<Knowledge>()
                .eq(Knowledge::getCategoryId, id)
                .eq(Knowledge::getDeleted, 0)
        );
        
        if (count > 0) {
            return Result.error("该分类下有知识文章，无法删除");
        }
        
        categoryMapper.deleteById(id);
        return Result.success();
    }
    
    @GetMapping("/list")
    public Result<PageResult<Knowledge>> getKnowledgeList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        
        Page<Knowledge> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Knowledge> wrapper = new LambdaQueryWrapper<>();
        
        if (categoryId != null) {
            wrapper.eq(Knowledge::getCategoryId, categoryId);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w
                .like(Knowledge::getTitle, keyword)
                .or()
                .like(Knowledge::getSummary, keyword)
                .or()
                .like(Knowledge::getTags, keyword)
            );
        }
        if (status != null) {
            wrapper.eq(Knowledge::getStatus, status);
        }
        
        wrapper.orderByDesc(Knowledge::getIsTop)
               .orderByDesc(Knowledge::getCreateTime);
        
        Page<Knowledge> result = knowledgeMapper.selectPage(pageParam, wrapper);
        
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent()));
    }
    
    @GetMapping("/{id}")
    public Result<Knowledge> getKnowledgeById(@PathVariable Long id) {
        Knowledge knowledge = knowledgeMapper.selectById(id);
        if (knowledge == null) {
            return Result.error("知识文章不存在");
        }
        
        knowledge.setViewCount(knowledge.getViewCount() + 1);
        knowledgeMapper.updateById(knowledge);
        
        return Result.success(knowledge);
    }
    
    @PostMapping
    @Transactional
    public Result<Void> createKnowledge(@RequestBody Knowledge knowledge,
                                          @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        String username = jwtUtils.getUsernameFromToken(token);
        
        knowledge.setAuthorId(userId);
        knowledge.setAuthorName(username);
        knowledge.setViewCount(0);
        knowledge.setLikeCount(0);
        knowledge.setStatus(1);
        knowledge.setIsTop(0);
        knowledge.setIsFeatured(0);
        knowledge.setDeleted(0);
        
        knowledgeMapper.insert(knowledge);
        
        return Result.success();
    }
    
    @PutMapping("/{id}")
    public Result<Void> updateKnowledge(@PathVariable Long id,
                                          @RequestBody Knowledge knowledge,
                                          @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        Knowledge existing = knowledgeMapper.selectById(id);
        if (existing == null) {
            return Result.error("知识文章不存在");
        }
        
        knowledge.setId(id);
        knowledge.setUpdateTime(LocalDateTime.now());
        knowledgeMapper.updateById(knowledge);
        
        return Result.success();
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteKnowledge(@PathVariable Long id) {
        knowledgeMapper.deleteById(id);
        return Result.success();
    }
    
    @PostMapping("/like/{id}")
    public Result<Void> likeKnowledge(@PathVariable Long id) {
        Knowledge knowledge = knowledgeMapper.selectById(id);
        if (knowledge == null) {
            return Result.error("知识文章不存在");
        }
        
        knowledge.setLikeCount(knowledge.getLikeCount() + 1);
        knowledgeMapper.updateById(knowledge);
        
        return Result.success();
    }
    
    @PostMapping("/toggle-top/{id}")
    public Result<Void> toggleTop(@PathVariable Long id) {
        Knowledge knowledge = knowledgeMapper.selectById(id);
        if (knowledge == null) {
            return Result.error("知识文章不存在");
        }
        
        knowledge.setIsTop(knowledge.getIsTop() == 1 ? 0 : 1);
        knowledgeMapper.updateById(knowledge);
        
        return Result.success();
    }
    
    @GetMapping("/faq/list")
    public Result<List<KnowledgeFAQ>> getFAQList(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        
        LambdaQueryWrapper<KnowledgeFAQ> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KnowledgeFAQ::getStatus, 1);
        
        if (categoryId != null) {
            wrapper.eq(KnowledgeFAQ::getCategoryId, categoryId);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w
                .like(KnowledgeFAQ::getQuestion, keyword)
                .or()
                .like(KnowledgeFAQ::getAnswer, keyword)
            );
        }
        
        wrapper.orderByAsc(KnowledgeFAQ::getSort)
               .orderByDesc(KnowledgeFAQ::getCreateTime);
        
        List<KnowledgeFAQ> list = faqMapper.selectList(wrapper);
        
        return Result.success(list);
    }
    
    @GetMapping("/faq/{id}")
    public Result<KnowledgeFAQ> getFAQById(@PathVariable Long id) {
        KnowledgeFAQ faq = faqMapper.selectById(id);
        if (faq == null) {
            return Result.error("FAQ不存在");
        }
        
        faq.setViewCount(faq.getViewCount() + 1);
        faqMapper.updateById(faq);
        
        return Result.success(faq);
    }
    
    @PostMapping("/faq")
    public Result<Void> createFAQ(@RequestBody KnowledgeFAQ faq) {
        faq.setViewCount(0);
        faq.setStatus(1);
        faq.setDeleted(0);
        faqMapper.insert(faq);
        
        return Result.success();
    }
    
    @PutMapping("/faq/{id}")
    public Result<Void> updateFAQ(@PathVariable Long id,
                                    @RequestBody KnowledgeFAQ faq) {
        KnowledgeFAQ existing = faqMapper.selectById(id);
        if (existing == null) {
            return Result.error("FAQ不存在");
        }
        
        faq.setId(id);
        faq.setUpdateTime(LocalDateTime.now());
        faqMapper.updateById(faq);
        
        return Result.success();
    }
    
    @DeleteMapping("/faq/{id}")
    public Result<Void> deleteFAQ(@PathVariable Long id) {
        faqMapper.deleteById(id);
        return Result.success();
    }
}
