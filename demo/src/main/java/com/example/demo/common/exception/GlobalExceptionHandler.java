package com.example.demo.common.exception;

import com.example.demo.common.api.R;
import com.example.demo.common.api.ResultCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 把异常收成统一响应。HTTP 状态保持 200，避免前端 HTTP 客户端把业务失败当成网络错误。
 * 拦截器里抛出的 BizException 同样会进入这里。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BizException.class)
    public R<Void> handleBiz(BizException exception) {
        return new R<>(exception.getCode(), null, exception.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public R<Void> handleUnknown(Exception exception) {
        log.error("未处理异常", exception);
        return R.fail(ResultCode.BIZ, "服务繁忙");
    }
}
