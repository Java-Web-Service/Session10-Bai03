package com.bai03.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class PerformanceAndLoggingAspect {

    @Around("execution(* com.bai03.service.InventoryService.*(..))")
    public Object trackPerformanceAndLog(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().getName();

        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;

            if (executionTime > 500) {
                log.warn("[Performance Alert] Hàm {} quá chậm ({} ms)", methodName, executionTime);
            } else {
                log.info("Hàm {} chạy mất {} ms.", methodName, executionTime);
            }
            return result;

        } catch (IllegalArgumentException e) {
            log.warn("[Business Warning] Vi phạm quy tắc nghiệp vụ tại hàm {}: {}", methodName, e.getMessage());
            throw e;
        } catch (DataAccessException e) {
            log.error("[System Error] Xung đột dữ liệu nghiêm trọng dưới tầng Database tại hàm {}: ", methodName, e);
            throw e;
        } catch (Exception e) {
            log.error("[Critical Error] Lỗi hệ thống không xác định xảy ra tại hàm {}: ", methodName, e);
            throw e;
        }
    }
}