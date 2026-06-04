package com.pet.module.foster.controller;

import com.pet.common.vo.Result;
import com.pet.module.foster.dto.FosterCheckinDTO;
import com.pet.module.foster.service.FosterService;
import com.pet.module.foster.vo.FosterDetailVO;
import com.pet.module.foster.vo.FosterRecordVO;
import com.pet.module.foster.vo.FosterSettlementVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "寄养服务")
@RestController
@RequestMapping("/v1/foster")
@RequiredArgsConstructor
public class FosterController {

    private final FosterService fosterService;

    @PostMapping("/checkin")
    @Operation(summary = "寄养入住")
    public Result<FosterRecordVO> checkin(@RequestAttribute("userId") Long userId,
                                          @Valid @RequestBody FosterCheckinDTO dto) {
        return Result.ok(fosterService.checkin(userId, dto));
    }

    @GetMapping
    @Operation(summary = "我的寄养列表")
    public Result<List<FosterRecordVO>> getMyRecords(@RequestAttribute("userId") Long userId) {
        return Result.ok(fosterService.getMyRecords(userId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "寄养记录详情（含日志时间轴）")
    public Result<FosterDetailVO> getDetail(@RequestAttribute("userId") Long userId,
                                            @PathVariable Long id) {
        return Result.ok(fosterService.getDetailWithLogs(userId, id));
    }

    @PostMapping("/{id}/settle")
    @Operation(summary = "退房结算")
    public Result<FosterSettlementVO> settle(@RequestAttribute("userId") Long userId,
                                             @PathVariable Long id) {
        return Result.ok(fosterService.settleFoster(userId, id));
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "取消寄养")
    public Result<Void> cancel(@RequestAttribute("userId") Long userId,
                               @PathVariable Long id) {
        fosterService.cancel(userId, id);
        return Result.ok();
    }

    @PutMapping("/{id}/checkin")
    @Operation(summary = "确认入住")
    public Result<Void> checkIn(@RequestAttribute("userId") Long userId,
                                @PathVariable Long id) {
        fosterService.checkIn(userId, id);
        return Result.ok();
    }
}
