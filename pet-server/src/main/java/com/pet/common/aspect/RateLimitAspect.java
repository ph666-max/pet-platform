package com.pet.common.aspect;

import com.pet.common.annotation.RateLimit;
import com.pet.common.exception.BizException;
import com.pet.common.exception.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.concurrent.TimeUnit;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class RateLimitAspect {

    private final StringRedisTemplate redisTemplate;

    @Around("@annotation(rateLimit)")
    public Object around(ProceedingJoinPoint joinPoint, RateLimit rateLimit) throws Throwable {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) return joinPoint.proceed();

        HttpServletRequest request = attributes.getRequest();
        String uri = request.getRequestURI();
        String userId = (String) request.getAttribute("username");
        String key = "rate:" + uri + ":" + (userId != null ? userId : getIp(request));

        try {
            long now = System.currentTimeMillis();
            long windowStart = now - rateLimit.timeWindowSeconds() * 1000L;

            // 移除窗口外的旧记录
            redisTemplate.opsForZSet().removeRangeByScore(key, 0, windowStart);

            // 统计当前窗口内的请求数
            Long count = redisTemplate.opsForZSet().zCard(key);

            if (count != null && count >= rateLimit.maxRequests()) {
                log.warn("接口限流: key={}, count={}", key, count);
                throw new BizException(ErrorCode.BAD_REQUEST.getCode(), rateLimit.message());
            }

            // 添加当前请求
            redisTemplate.opsForZSet().add(key, String.valueOf(now), now);
            redisTemplate.expire(key, rateLimit.timeWindowSeconds(), TimeUnit.SECONDS);
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            // Redis 不可用时放行，不阻塞正常请求
            log.warn("限流组件 Redis 不可用，放行请求: {}", e.getMessage());
        }

        return joinPoint.proceed();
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
