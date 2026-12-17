package com.example.demo.common.api;

/**
 * 统一响应体：{ code, data, msg }。
 * 成功时 msg 为空字符串；失败时 data 为 null，msg 是可以直接展示给用户的中文原因。
 */
public class R<T> {

    private int code;
    private T data;
    private String msg;

    public R() {
    }

    public R(int code, T data, String msg) {
        this.code = code;
        this.data = data;
        this.msg = msg;
    }

    public static <T> R<T> ok(T data) {
        return new R<>(ResultCode.SUCCESS.getCode(), data, "");
    }

    /** 成功但仍要给前端一句说明时使用，例如找回密码不暴露邮箱是否存在。 */
    public static <T> R<T> ok(T data, String msg) {
        return new R<>(ResultCode.SUCCESS.getCode(), data, msg);
    }

    public static <T> R<T> ok() {
        return ok(null);
    }

    public static <T> R<T> fail(ResultCode resultCode, String msg) {
        return new R<>(resultCode.getCode(), null, msg);
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}
