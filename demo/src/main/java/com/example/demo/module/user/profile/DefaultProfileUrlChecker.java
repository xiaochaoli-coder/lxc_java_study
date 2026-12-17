package com.example.demo.module.user.profile;

import com.example.demo.common.api.ResultCode;
import com.example.demo.common.exception.BizException;

/**
 * 媒体模块尚未接入时的默认校验。空字符串表示清空图片，允许保存。
 * 媒体模块提供自己的 ProfileUrlChecker 之后，去掉 {@link ProfileUrlCheckerConfiguration} 里的默认 Bean。
 */
public class DefaultProfileUrlChecker implements ProfileUrlChecker {

    @Override
    public void check(String url) {
        if (url == null || url.isEmpty()) {
            return;
        }
        boolean http = url.startsWith("http://") || url.startsWith("https://");
        if (!http || url.contains("..")) {
            throw new BizException(ResultCode.BIZ, "图片地址无效");
        }
    }
}
