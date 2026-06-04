package com.pet.common.aspect;

import com.pet.common.annotation.OperationLog;
import com.pet.common.entity.OperationLogEntity;
import com.pet.common.mapper.OperationLogMapper;
import com.pet.common.util.SnowflakeIdUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final OperationLogMapper operationLogMapper;

    @Around("@annotation(operationLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperationLog operationLog) throws Throwable {
        long start = System.currentTimeMillis();
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        String username = attributes != null ? (String) attributes.getRequest().getAttribute("username") : "unknown";
        String ip = attributes != null ? getIp(attributes.getRequest()) : "unknown";
        String method = joinPoint.getSignature().toShortString();
        String desc = operationLog.value();
        Long userId = attributes != null ? (Long) attributes.getRequest().getAttribute("userId") : null;
        String role = attributes != null ? (String) attributes.getRequest().getAttribute("role") : null;
        Long storeId = attributes != null ? (Long) attributes.getRequest().getAttribute("storeId") : null;

        OperationLogEntity logEntity = new OperationLogEntity();
        logEntity.setId(SnowflakeIdUtil.nextId());
        logEntity.setUserId(userId);
        logEntity.setUsername(username);
        logEntity.setRole(role);
        logEntity.setStoreId(storeId);
        logEntity.setIp(ip);
        logEntity.setMethod(method);
        logEntity.setDescription(desc);
        logEntity.setCreateTime(LocalDateTime.now());

        try {
            Object result = joinPoint.proceed();
            long cost = System.currentTimeMillis() - start;
            logEntity.setStatus(1);
            logEntity.setCostMs(cost);
            saveLog(logEntity);
            return result;
        } catch (Throwable e) {
            long cost = System.currentTimeMillis() - start;
            logEntity.setStatus(0);
            logEntity.setErrorMsg(e.getMessage());
            logEntity.setCostMs(cost);
            saveLog(logEntity);
            throw e;
        }
    }

    @Async
    protected void saveLog(OperationLogEntity logEntity) {
        try {
            operationLogMapper.insert(logEntity);
        } catch (Exception e) {
            log.warn("操作日志入库失败: {}", e.getMessage());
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
