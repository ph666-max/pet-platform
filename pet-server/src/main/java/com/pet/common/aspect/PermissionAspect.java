package com.pet.common.aspect;

import com.pet.common.annotation.RequirePermission;
import com.pet.common.exception.BizException;
import com.pet.module.store.service.RoleService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

@Slf4j
@Aspect
@Component
@Order(1)
@RequiredArgsConstructor
public class PermissionAspect {

    private final RoleService roleService;

    @Around("@annotation(requirePermission)")
    public Object aroundMethod(ProceedingJoinPoint joinPoint, RequirePermission requirePermission) throws Throwable {
        checkPermission(requirePermission.value());
        return joinPoint.proceed();
    }

    @Around("@within(requirePermission)")
    public Object aroundType(ProceedingJoinPoint joinPoint, RequirePermission requirePermission) throws Throwable {
        checkPermission(requirePermission.value());
        return joinPoint.proceed();
    }

    private void checkPermission(String requiredPerm) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new BizException(401, "未登录或Token已过期");
        }

        HttpServletRequest request = attributes.getRequest();
        Long userId = (Long) request.getAttribute("userId");

        if (userId == null) {
            throw new BizException(401, "未登录或Token已过期");
        }

        List<String> permissions = roleService.getPermissionsByAdminId(userId);

        if (permissions.isEmpty()) {
            log.warn("权限拒绝: userId={}, 无角色或权限为空", userId);
            throw new BizException(403, "无权限访问");
        }

        if (!permissions.contains(requiredPerm)) {
            log.warn("权限拒绝: userId={}, required={}", userId, requiredPerm);
            throw new BizException(403, "无权限访问");
        }
    }
}
