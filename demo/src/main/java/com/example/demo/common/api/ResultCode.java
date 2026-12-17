package com.example.demo.common.api;

/**
 * 业务状态码。HTTP 状态始终保持 200，前端根据这里的 code 判断成败。
 * 社区模块继续复用这组编码，不要在各模块里另起一套。
 */
public enum ResultCode {

    SUCCESS(200),
    UNAUTHORIZED(401),
    TOKEN_EXPIRED(4000),
    DISABLED(4001),
    OFFLINE(4002),
    FORBIDDEN(4403),
    LOGIN_EXPIRED(7009),
    BIZ(9999);

    private final int code;

    ResultCode(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
