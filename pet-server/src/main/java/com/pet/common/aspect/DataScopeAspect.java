package com.pet.common.aspect;

import com.pet.common.annotation.DataScope;
import com.pet.module.store.service.EmployeeService;
import com.pet.module.store.vo.EmployeeVO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class DataScopeAspect {

    private final EmployeeService employeeService;

    @Around("@annotation(dataScope)")
    public Object around(ProceedingJoinPoint joinPoint, DataScope dataScope) throws Throwable {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return joinPoint.proceed();
        }

        HttpServletRequest request = attributes.getRequest();
        String role = (String) request.getAttribute("role");
        Long userId = (Long) request.getAttribute("userId");

        if (!"employee".equals(role) || userId == null) {
            return joinPoint.proceed();
        }

        if (request.getAttribute("storeId") != null) {
            return joinPoint.proceed();
        }

        try {
            EmployeeVO emp = employeeService.getByUserId(userId);
            if (emp != null && emp.getStoreId() != null) {
                request.setAttribute("storeId", emp.getStoreId());
                log.debug("数据权限注入: userId={}, storeId={}", userId, emp.getStoreId());
            }
        } catch (Exception e) {
            log.warn("数据权限注入失败: userId={}, error={}", userId, e.getMessage());
        }

        return joinPoint.proceed();
    }
}
