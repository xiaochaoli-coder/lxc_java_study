package com.example.demo.common.auth;

import java.util.Optional;

/**
 * 从 Authorization 头解析当前用户。
 * 社区模块只依赖这个接口。用户模块提供唯一实现，后续更换令牌方案时只替换实现类。
 */
public interface CurrentUserResolver {

    /**
     * 请求头为空时返回 empty，表示匿名。
     * 请求头有内容但无法证明身份时抛出 BizException，不能把非法令牌悄悄当成游客。
     */
    Optional<CurrentUser> resolve(String authorizationHeader);
}
