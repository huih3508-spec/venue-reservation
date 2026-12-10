package com.example.venue.config;

import com.example.venue.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.example.venue.common.BizException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** ① @Valid 校验失败：返回第一条错误，前端可直接弹 ElMessage */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<?> handleValid(MethodArgumentNotValidException e) {
        FieldError first = e.getBindingResult().getFieldErrors().stream().findFirst().orElse(null);
        String msg = (first == null) ? "参数校验失败" : first.getDefaultMessage();
        return Result.fail(400, msg);
    }

    /** ② 路径/查询参数类型不对，例如 /venue/detail/abc */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public Result<?> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        return Result.fail(400, "参数格式错误：" + e.getName());
    }

    /** ③ 请求体不是合法 JSON */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<?> handleNotReadable(HttpMessageNotReadableException e) {
        return Result.fail(400, "请求体格式错误，请检查 JSON");
    }

    /** ④ 数据库约束冲突（唯一索引、外键等），单独给 409，别混进业务 400 */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public Result<?> handleDataIntegrity(DataIntegrityViolationException e) {
        log.warn("数据库约束冲突：{}", e.getMostSpecificCause().getMessage());
        return Result.fail(409, "数据冲突：该记录已存在或被占用");
    }

    /** 带状态码的业务异常：越权 403、冲突 409 等 */
    @ExceptionHandler(BizException.class)
    public Result<?> handleBiz(BizException e) {
        log.warn("业务异常({})：{}", e.getCode(), e.getMessage());
        return Result.fail(e.getCode(), e.getMessage());
    }

    /** ⑤ 业务错误：Service 里 throw new RuntimeException("...") 走这里 */
    @ExceptionHandler(RuntimeException.class)
    public Result<?> handleRuntime(RuntimeException e) {
        log.warn("业务异常：{}", e.getMessage());
        return Result.fail(400, e.getMessage());
    }

    /** ⑥ 兜底：真正的代码异常 */
    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        log.error("服务器内部错误", e);
        return Result.fail(500, "服务器内部错误，请稍后再试");
    }
}