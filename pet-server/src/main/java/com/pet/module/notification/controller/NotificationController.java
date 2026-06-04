package com.pet.module.notification.controller;

import com.pet.common.exception.BizException;
import com.pet.common.exception.ErrorCode;
import com.pet.common.vo.PageVO;
import com.pet.common.vo.Result;
import com.pet.module.notification.entity.Notification;
import com.pet.module.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Tag(name = "消息通知")
@RestController
@RequestMapping("/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    private Long getUserId(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return userId;
    }

    @GetMapping
    @Operation(summary = "通知列表（支持搜索筛选）")
    public Result<PageVO<Notification>> getList(HttpServletRequest request,
                                                 @RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "20") int size,
                                                 @RequestParam(required = false) Integer type,
                                                 @RequestParam(required = false) Integer readStatus,
                                                 @RequestParam(required = false) String keyword,
                                                 @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startDate,
                                                 @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endDate) {
        return Result.ok(notificationService.search(getUserId(request), type, readStatus, keyword, startDate, endDate, page, size));
    }

    @GetMapping("/unread-count")
    @Operation(summary = "未读通知数")
    public Result<Long> getUnreadCount(HttpServletRequest request) {
        return Result.ok(notificationService.getUnreadCount(getUserId(request)));
    }

    @PutMapping("/{id}/read")
    @Operation(summary = "标记已读")
    public Result<Void> markAsRead(HttpServletRequest request, @PathVariable Long id) {
        notificationService.markAsRead(getUserId(request), id);
        return Result.ok();
    }

    @PutMapping("/read-all")
    @Operation(summary = "全部已读")
    public Result<Void> markAllAsRead(HttpServletRequest request) {
        notificationService.markAllAsRead(getUserId(request));
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除通知")
    public Result<Void> delete(HttpServletRequest request, @PathVariable Long id) {
        notificationService.delete(getUserId(request), id);
        return Result.ok();
    }
}
