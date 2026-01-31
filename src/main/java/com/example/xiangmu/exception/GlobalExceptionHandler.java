package com.example.xiangmu.exception;

import com.example.xiangmu.vo.RespBean;
import com.example.xiangmu.vo.RespBean; // 如果你没定义枚举，就直接写code和message
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLIntegrityConstraintViolationException;

/**
 * 全局异常处理切面
 * 只要 Controller 抛出异常，都会被这里捕获
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. 处理通用异常 (兜底)
    @ExceptionHandler(Exception.class)
    public RespBean ExceptionHandler(Exception e) {
        e.printStackTrace(); // 打印堆栈到控制台，方便排查
        return RespBean.error(500, "服务端异常：" + e.getMessage());
    }

    // 2. 处理特定的数据库异常 (比如重复抢购触发的唯一索引冲突)
    @ExceptionHandler(SQLIntegrityConstraintViolationException.class)
    public RespBean SQLIntegrityConstraintViolationExceptionHandler(SQLIntegrityConstraintViolationException e) {
        return RespBean.error(500, "该数据已存在，请勿重复操作！");
    }

    // 3. 处理参数校验异常 (比如 @NotNull 校验失败)
    @ExceptionHandler(BindException.class)
    public RespBean BindExceptionHandler(BindException e) {
        RespBean respBean = RespBean.error(500, "参数校验异常：" + e.getBindingResult().getAllErrors().get(0).getDefaultMessage());
        return respBean;
    }
}