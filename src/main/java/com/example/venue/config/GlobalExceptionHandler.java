package com.example.venue.config;

import com.example.venue.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice  //"全局控制器增强"注解  作用: 标记这是全局异常处理器
public class GlobalExceptionHandler {

    //业务错误：Service 里主动" throw new RuntimeException("...") "的走这里
    @ExceptionHandler(RuntimeException.class) //声明下面这个方法专门处理'RuntimeException'类型的异常
    public Result<?> handleRuntime(RuntimeException e){ //RuntimeException e : 框架把实际抛出的异常对象传进来
        return Result.fail(400, e.getMessage());  //e.getMessage()：取异常里携带的提示文字；
    }

    //代码错误：兜底：真正的代码异常，返回 500，同时把堆栈打到控制台
    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e){
        log.error("服务器内部错误", e);
        return Result.fail(500, "服务器内部错误，请稍后再试");
    }
}

//让全局异常处理器区分「业务错误」和「代码错误」
//注意：handleRuntime在前，Spring会优先匹配更具体的异常类型。
//这是全局异常处理器：业务代码里抛出的'RuntimeException'不再直接变成难看的服务器错误页面，而是被统一接住，包装成标准的'Result.fail(...)'返回给前端。
//前面 Service 里那些'throw new RuntimeException(...)'（用户名已存在、密码错误、库存不足等），最终都由它兜底。
//Result<?> : 返回统一包装，'?' 是通配泛型，表示 data 类型不确定
//这里失败响应的 data 通常是 null 或 提示信息，类型不明确，所以用 "Result<?>"