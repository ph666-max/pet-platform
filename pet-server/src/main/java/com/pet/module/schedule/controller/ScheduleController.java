package com.pet.module.schedule.controller;

import com.pet.common.vo.Result;
import com.pet.module.schedule.dto.ScheduleGenerateDTO;
import com.pet.module.schedule.dto.ScheduleTemplateDTO;
import com.pet.module.schedule.entity.ScheduleInstance;
import com.pet.module.schedule.entity.ScheduleTemplate;
import com.pet.module.schedule.service.ScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "排班管理（管理员）")
@RestController
@RequestMapping("/v1/admin/schedules")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    // ========== 排班模板 CRUD ==========

    @PostMapping("/templates")
    @Operation(summary = "创建排班模板")
    public Result<ScheduleTemplate> createTemplate(@Valid @RequestBody ScheduleTemplateDTO dto) {
        return Result.ok(scheduleService.createTemplate(dto));
    }

    @PutMapping("/templates/{id}")
    @Operation(summary = "编辑排班模板")
    public Result<ScheduleTemplate> updateTemplate(@PathVariable Long id, @Valid @RequestBody ScheduleTemplateDTO dto) {
        return Result.ok(scheduleService.updateTemplate(id, dto));
    }

    @DeleteMapping("/templates/{id}")
    @Operation(summary = "删除排班模板")
    public Result<Void> deleteTemplate(@PathVariable Long id) {
        scheduleService.deleteTemplate(id);
        return Result.ok();
    }

    @GetMapping("/templates/{id}")
    @Operation(summary = "查询排班模板详情")
    public Result<ScheduleTemplate> getTemplate(@PathVariable Long id) {
        return Result.ok(scheduleService.getTemplate(id));
    }

    @GetMapping("/templates")
    @Operation(summary = "排班模板列表")
    public Result<List<ScheduleTemplate>> listTemplates(
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) Integer serviceType) {
        return Result.ok(scheduleService.listTemplates(storeId, serviceType));
    }

    // ========== 排班实例管理 ==========

    @PostMapping("/generate")
    @Operation(summary = "生成排班实例")
    public Result<Void> generateInstances(@Valid @RequestBody ScheduleGenerateDTO dto) {
        scheduleService.generateInstances(dto);
        return Result.ok();
    }

    @GetMapping("/instances")
    @Operation(summary = "查询排班实例")
    public Result<List<ScheduleInstance>> getInstances(
            @RequestParam Long storeId,
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(required = false) Integer serviceType) {
        return Result.ok(scheduleService.getInstances(storeId,
                java.time.LocalDate.parse(startDate),
                java.time.LocalDate.parse(endDate),
                serviceType));
    }

    @PutMapping("/instances/{id}")
    @Operation(summary = "手动调整实例容量")
    public Result<Void> updateInstanceCapacity(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        scheduleService.updateInstanceCapacity(id, body.get("maxCapacity"));
        return Result.ok();
    }

    @PostMapping("/sync")
    @Operation(summary = "全量同步排班到Redis")
    public Result<Void> syncAllToRedis() {
        scheduleService.syncAllToRedis();
        return Result.ok();
    }
}
