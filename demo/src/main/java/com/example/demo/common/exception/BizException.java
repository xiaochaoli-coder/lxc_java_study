package com.example.demo.common.exception;

import com.example.demo.common.api.ResultCode;

/**
 * 可预期的业务失败。拦截器和 Service 抛出它，由全局异常处理转成统一响应，不把堆栈返回给前端。
 */
public class BizException extends RuntimeException {

    private final int code;

    public BizException(ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
    }

    public int getCode() {
        return code;
    }
}
