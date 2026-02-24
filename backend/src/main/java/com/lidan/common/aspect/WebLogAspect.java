package com.lidan.common.aspect;

import cn.hutool.json.JSONUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

/**
 * 统一日志处理切面
 */
@Aspect
@Component
@Slf4j
public class WebLogAspect {

    /**
     * 定义切入点，切入点为com.lidan.module下的所有controller包的public方法
     */
    @Pointcut("execution(public * com.lidan.module..controller..*.*(..))")
    public void webLog() {}

    /**
     * 环绕通知
     */
    @Around("webLog()")
    public Object doAround(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        // 获取当前请求对象
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes.getRequest();

        // 记录请求信息
        log.info("========================================== Start ==========================================");
        log.info("URL            : {}", request.getRequestURL().toString());
        log.info("HTTP Method    : {}", request.getMethod());
        log.info("Class Method   : {}.{}", proceedingJoinPoint.getSignature().getDeclaringTypeName(), proceedingJoinPoint.getSignature().getName());
        log.info("IP             : {}", request.getRemoteAddr());

        // 打印请求参数
        try {
            Object[] args = proceedingJoinPoint.getArgs();
            List<Object> logArgs = new ArrayList<>();
            for (Object arg : args) {
                if (arg instanceof HttpServletRequest || arg instanceof HttpServletResponse || arg instanceof MultipartFile) {
                    continue;
                }
                logArgs.add(arg);
            }
            log.info("Request Args   : {}", JSONUtil.toJsonStr(logArgs));
        } catch (Exception e) {
            log.warn("Request Args print failed: {}", e.getMessage());
        }

        // 执行目标方法
        Object result = proceedingJoinPoint.proceed();

        // 打印响应结果
        try {
            log.info("Response Args  : {}", JSONUtil.toJsonStr(result));
        } catch (Exception e) {
            log.warn("Response Args print failed: {}", e.getMessage());
        }
        
        log.info("Time-Consuming : {} ms", System.currentTimeMillis() - startTime);
        log.info("=========================================== End ===========================================");

        return result;
    }
}
