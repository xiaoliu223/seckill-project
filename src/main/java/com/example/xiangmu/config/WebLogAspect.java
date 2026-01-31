package com.example.xiangmu.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
@Slf4j
public class WebLogAspect {

    // 定义切点：拦截 controller 包下的所有方法
    @Pointcut("execution(public * com.example.xiangmu.controller.*.*(..))")
    public void webLog() {}

    @Around("webLog()")
    public Object doAround(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        // 执行目标方法
        Object result = proceedingJoinPoint.proceed();

        // 打印出参 (可选，因为可能太长)
        // log.info("Response Args  : {}", new ObjectMapper().writeValueAsString(result));

        // 计算耗时
        log.info("Time-Consuming : {} ms", System.currentTimeMillis() - startTime);
        return result;
    }

    @Before("webLog()")
    public void doBefore(JoinPoint joinPoint) throws Throwable {
        // 开始打印请求日志
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes.getRequest();

        log.info("========================================== Start ==========================================");
        log.info("URL            : {}", request.getRequestURL().toString());
        log.info("HTTP Method    : {}", request.getMethod());
        log.info("Class Method   : {}.{}", joinPoint.getSignature().getDeclaringTypeName(), joinPoint.getSignature().getName());
        log.info("IP             : {}", request.getRemoteAddr());
        // --- 【修改开始】 安全打印参数 ---
        Object[] args = joinPoint.getArgs();
        // 创建一个新数组或列表，只装能打印的东西
        java.util.List<Object> logArgs = new java.util.ArrayList<>();

        for (Object arg : args) {
            // 如果参数是 Request、Response 或者 MultipartFile (文件上传)，直接跳过，不打印
            if (arg instanceof jakarta.servlet.http.HttpServletRequest
                    || arg instanceof jakarta.servlet.http.HttpServletResponse
                    || arg instanceof org.springframework.web.multipart.MultipartFile) {
                continue;
            }
            logArgs.add(arg);
        }

        // 只打印过滤后的参数列表
        log.info("Request Args   : {}", new ObjectMapper().writeValueAsString(logArgs));
        // --- 【修改结束】 ---
    }


    @After("webLog()")
    public void doAfter() throws Throwable {
        log.info("=========================================== End ===========================================");
        // 每个请求之间空一行
        log.info("");
    }
}