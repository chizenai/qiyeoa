package com.qiyeoa.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qiyeoa.common.Result;
import com.qiyeoa.entity.Dept;
import com.qiyeoa.mapper.DeptMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/system/dept")
public class DeptController {
    
    @Autowired
    private DeptMapper deptMapper;
    
    @GetMapping("/list")
    public Result<List<Dept>> list(
            @RequestParam(required = false) String deptName,
            @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<Dept> wrapper = new LambdaQueryWrapper<>();
        if (deptName != null && !deptName.isEmpty()) {
            wrapper.like(Dept::getDeptName, deptName);
        }
        if (status != null) {
            wrapper.eq(Dept::getStatus, status);
        }
        wrapper.eq(Dept::getDeleted, 0).orderByAsc(Dept::getSort);
        List<Dept> list = deptMapper.selectList(wrapper);
        return Result.success(list);
    }
    
    @GetMapping("/tree")
    public Result<List<Dept>> tree() {
        LambdaQueryWrapper<Dept> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dept::getDeleted, 0).eq(Dept::getStatus, 1).orderByAsc(Dept::getSort);
        List<Dept> allDepts = deptMapper.selectList(wrapper);
        
        Map<Long, List<Dept>> deptMap = allDepts.stream()
                .collect(Collectors.groupingBy(Dept::getParentId));
        
        List<Dept> rootDepts = deptMap.getOrDefault(0L, new ArrayList<>());
        buildTree(rootDepts, deptMap);
        
        return Result.success(rootDepts);
    }
    
    private void buildTree(List<Dept> depts, Map<Long, List<Dept>> deptMap) {
        for (Dept dept : depts) {
            List<Dept> children = deptMap.getOrDefault(dept.getId(), new ArrayList<>());
            dept.setChildren(children);
            if (!children.isEmpty()) {
                buildTree(children, deptMap);
            }
        }
    }
    
    @GetMapping("/{id}")
    public Result<Dept> getById(@PathVariable Long id) {
        Dept dept = deptMapper.selectById(id);
        return Result.success(dept);
    }
    
    @PostMapping
    public Result<Void> create(@RequestBody Dept dept) {
        dept.setDeleted(0);
        deptMapper.insert(dept);
        return Result.success();
    }
    
    @PutMapping
    public Result<Void> update(@RequestBody Dept dept) {
        deptMapper.updateById(dept);
        return Result.success();
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Dept dept = new Dept();
        dept.setId(id);
        dept.setDeleted(1);
        deptMapper.updateById(dept);
        return Result.success();
    }
}
