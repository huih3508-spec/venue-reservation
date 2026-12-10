package com.example.venue.common;

/**
 * 带 HTTP 状态码的业务异常。
 加一个带状态码的业务异常（这样"无权限"能返回 403 而不是 400） * 普通业务错误用 RuntimeException（400），越权用 BizException(403, "..."）。
 */
public class BizException extends RuntimeException {
    private final int code;

    public BizException(int code, String msg) {
        super(msg);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
// 加一个带状态码的业务异常（这样"无权限"能返回 403 而不是 400）