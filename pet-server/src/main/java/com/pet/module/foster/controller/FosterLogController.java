package com.pet.module.foster.controller;

import com.pet.common.vo.Result;
import com.pet.module.foster.dto.FosterLogDTO;
import com.pet.module.foster.service.FosterLogService;
import com.pet.module.foster.vo.FosterLogVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "寄养日志")
@RestController
@RequestMapping("/v1/foster")
@RequiredArgsConstructor
public class FosterLogController {

    private final FosterLogService fosterLogService;

    @PostMapping("/{id}/logs")
    @Operation(summary = "录入寄养日志")
    public Result<FosterLogVO> createLog(@RequestAttribute("userId") Long userId,
                                         @PathVariable Long id,
                                         @Valid @RequestBody FosterLogDTO dto) {
        return Result.ok(fosterLogService.createLog(userId, id, dto));
    }

    @GetMapping("/{id}/logs")
    @Operation(summary = "查询寄养日志列表")
    public Result<List<FosterLogVO>> getLogs(@RequestAttribute("userId") Long userId,
                                             @PathVariable Long id) {
        return Result.ok(fosterLogService.getLogs(userId, id));
    }
}
