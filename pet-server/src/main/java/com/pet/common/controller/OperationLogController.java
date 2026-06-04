package com.pet.common.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.common.annotation.RequirePermission;
import com.pet.common.entity.OperationLogEntity;
import com.pet.common.mapper.OperationLogMapper;
import com.pet.common.vo.PageVO;
import com.pet.common.vo.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/system/operation-logs")
@RequiredArgsConstructor
public class OperationLogController {

    private final OperationLogMapper operationLogMapper;

    @GetMapping
    @RequirePermission("system:log")
    public Result<PageVO<OperationLogEntity>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {

        LambdaQueryWrapper<OperationLogEntity> wrapper = new LambdaQueryWrapper<>();
        if (username != null && !username.isBlank()) {
            wrapper.like(OperationLogEntity::getUsername, username.trim());
        }
        if (status != null) {
            wrapper.eq(OperationLogEntity::getStatus, status);
        }
        if (startTime != null) {
            wrapper.ge(OperationLogEntity::getCreateTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(OperationLogEntity::getCreateTime, endTime);
        }
        wrapper.orderByDesc(OperationLogEntity::getCreateTime);

        Page<OperationLogEntity> result = operationLogMapper.selectPage(new Page<>(page, size), wrapper);
        return Result.ok(new PageVO<>(result.getRecords(), result.getTotal(), page, size));
    }
}
