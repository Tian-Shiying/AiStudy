package com.example.demo.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

/**
 * 统一日志切面
 * 用于拦截 Service 层关键方法，记录执行参数、耗时及结果概要
 */
@Slf4j
@Aspect
@Component
public class LoggingAspect {

    /**
     * 拦截 YanyunAssistantService 的所有公共方法
     */
    @Around("execution(* com.example.demo.service.yanyun.YanyunAssistantService.*(..))")
    public Object logYanyunService(ProceedingJoinPoint joinPoint) throws Throwable {
        return logServiceExecution(joinPoint, "[AI-Call]");
    }

    /**
     * 拦截 WikiCrawlerServiceImpl 的所有公共方法
     */
    @Around("execution(* com.example.demo.service.impl.WikiCrawlerServiceImpl.*(..))")
    public Object logWikiService(ProceedingJoinPoint joinPoint) throws Throwable {
        return logServiceExecution(joinPoint, "[Wiki-Crawl]");
    }

    /**
     * 通用 Service 层日志记录逻辑
     */
    private Object logServiceExecution(ProceedingJoinPoint joinPoint, String tag) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String methodName = signature.getMethod().getName();
        Object[] args = joinPoint.getArgs();

        // 记录请求参数
        if (args.length > 0 && args[0] instanceof String) {
            log.info("{} 调用方法: {}, 参数: {}", tag, methodName, args[0]);
        } else {
            log.info("{} 调用方法: {}, 参数个数: {}", tag, methodName, args.length);
        }

        long startTime = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;

            // 记录执行成功及耗时
            if (result instanceof String) {
                String resStr = (String) result;
                String summary = resStr.length() > 100 ? resStr.substring(0, 100) + "..." : resStr;
                log.info("{} 方法 {} 执行成功, 耗时: {}ms, 结果概要: {}", tag, methodName, duration, summary);
            } else {
                log.info("{} 方法 {} 执行成功, 耗时: {}ms", tag, methodName, duration);
            }
            return result;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            // 记录异常信息
            log.error("{} 方法 {} 执行失败, 耗时: {}ms, 错误: {}", tag, methodName, duration, e.getMessage(), e);
            throw e;
        }
    }
}
