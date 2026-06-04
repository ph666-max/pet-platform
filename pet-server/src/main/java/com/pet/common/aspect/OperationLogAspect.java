package com.pet.common.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pet.common.annotation.OperationLog;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Set;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final ObjectMapper objectMapper;

    private static final Set<String> SENSITIVE_FIELDS = Set.of("password", "oldPassword", "newPassword", "confirmPassword", "secret", "token", "creditCard");

    @Around("@annotation(operationLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperationLog operationLog) throws Throwable {
        long start = System.currentTimeMillis();
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        String operator = attributes != null ? (String) attributes.getRequest().getAttribute("username") : "unknown";
        String ip = attributes != null ? getIp(attributes.getRequest()) : "unknown";
        String method = joinPoint.getSignature().toShortString();
        String desc = operationLog.value();
        Long userId = attributes != null ? (Long) attributes.getRequest().getAttribute("userId") : null;
        String role = attributes != null ? (String) attributes.getRequest().getAttribute("role") : null;
        Long storeId = attributes != null ? (Long) attributes.getRequest().getAttribute("storeId") : null;

        try {
            Object result = joinPoint.proceed();
            long cost = System.currentTimeMillis() - start;
            log.info("操作日志: operator={}({}), role={}, storeId={}, ip={}, method={}, desc={}, cost={}ms",
                    operator, userId, role, storeId, ip, method, desc, cost);
            return result;
        } catch (Throwable e) {
            long cost = System.currentTimeMillis() - start;
            log.warn("操作日志(异常): operator={}({}), role={}, storeId={}, ip={}, method={}, desc={}, cost={}ms, error={}",
                    operator, userId, role, storeId, ip, method, desc, cost, e.getMessage());
            throw e;
        }
    }

    private String getIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip.contains(",") ? ip.split(",")[0].trim() : ip;
    }
}
