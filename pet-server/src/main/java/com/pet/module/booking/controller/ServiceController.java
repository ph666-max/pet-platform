package com.pet.module.booking.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pet.common.vo.Result;
import com.pet.module.booking.entity.Service;
import com.pet.module.booking.mapper.ServiceMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "服务接口")
@RestController
@RequestMapping("/v1/services")
@RequiredArgsConstructor
public class ServiceController {

    private final ServiceMapper serviceMapper;

    @GetMapping
    @Operation(summary = "获取服务列表")
    public Result<List<Service>> list(@RequestParam(required = false) String type) {
        LambdaQueryWrapper<Service> wrapper = new LambdaQueryWrapper<Service>()
                .eq(Service::getStatus, 1)
                .eq(type != null && !type.isEmpty(), Service::getType, type)
                .orderByAsc(Service::getPrice);
        return Result.ok(serviceMapper.selectList(wrapper));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取服务详情")
    public Result<Service> detail(@PathVariable Long id) {
        return Result.ok(serviceMapper.selectById(id));
    }
}
