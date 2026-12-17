package com.example.demo.module.user.profile;

/**
 * 头像和背景地址校验端口。
 * 媒体模块完成后提供自己的实现，要求地址属于本站公开域名。
 * 在那之前使用 {@link DefaultProfileUrlChecker}，只拒绝明显不合法的地址。
 */
public interface ProfileUrlChecker {

    void check(String url);
}
