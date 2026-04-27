package com.qiyeoa.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qiyeoa.common.Result;
import com.qiyeoa.entity.Position;
import com.qiyeoa.mapper.PositionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system/position")
public class PositionController {
    
    @Autowired
    private PositionMapper positionMapper;
    
    @GetMapping("/list")
    public Result<List<Position>> list(
            @RequestParam(required = false) String positionName,
            @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<Position> wrapper = new LambdaQueryWrapper<>();
        if (positionName != null && !positionName.isEmpty()) {
            wrapper.like(Position::getPositionName, positionName);
        }
        if (status != null) {
            wrapper.eq(Position::getStatus, status);
        }
        wrapper.eq(Position::getDeleted, 0).orderByAsc(Position::getSort);
        List<Position> list = positionMapper.selectList(wrapper);
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result<Position> getById(@PathVariable Long id) {
        Position position = positionMapper.selectById(id);
        return Result.success(position);
    }
    
    @PostMapping
    public Result<Void> create(@RequestBody Position position) {
        position.setDeleted(0);
        positionMapper.insert(position);
        return Result.success();
    }
    
    @PutMapping
    public Result<Void> update(@RequestBody Position position) {
        positionMapper.updateById(position);
        return Result.success();
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Position position = new Position();
        position.setId(id);
        position.setDeleted(1);
        positionMapper.updateById(position);
        return Result.success();
    }
}
