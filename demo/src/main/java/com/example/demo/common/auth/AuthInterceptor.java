package com.example.demo.common.auth;

import com.example.demo.common.api.ResultCode;
import com.example.demo.common.exception.BizException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Optional;

/**
 * 每个请求进 Controller 之前确认身份。
 * 公开接口带了合法令牌时也会写入当前用户，方便以后的社区列表计算点赞、关注状态。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final CurrentUserResolver currentUserResolver;
    private final LoginGate loginGate;

    public AuthInterceptor(CurrentUserResolver currentUserResolver, LoginGate loginGate) {
        this.currentUserResolver = currentUserResolver;
        this.loginGate = loginGate;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        Optional<CurrentUser> currentUser = currentUserResolver.resolve(request.getHeader("Authorization"));
        currentUser.ifPresent(CurrentUserHolder::set);

        RequirePermission permission = permissionOf(handlerMethod);
        boolean needAdmin = annotated(handlerMethod, RequireAdmin.class);
        boolean needLogin = needAdmin || permission != null || annotated(handlerMethod, RequireLogin.class);
        if (needLogin && currentUser.isEmpty()) {
            throw new BizException(ResultCode.UNAUTHORIZED, "未登录");
        }
        if (currentUser.isPresent()) {
            loginGate.check(currentUser.get(), request.getRequestURI());
        }
        if (needAdmin && !currentUser.get().isAdmin()) {
            throw new BizException(ResultCode.FORBIDDEN, "无权限");
        }
        if (permission != null && !currentUser.get().hasPermission(permission.value())) {
            throw new BizException(ResultCode.FORBIDDEN, "无权限");
        }
        return true;
    }

    private RequirePermission permissionOf(HandlerMethod handlerMethod) {
        RequirePermission onMethod = handlerMethod.getMethodAnnotation(RequirePermission.class);
        if (onMethod != null) {
            return onMethod;
        }
        return handlerMethod.getBeanType().getAnnotation(RequirePermission.class);
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        CurrentUserHolder.clear();
    }

    private boolean annotated(HandlerMethod handlerMethod, Class<? extends java.lang.annotation.Annotation> annotation) {
        return handlerMethod.hasMethodAnnotation(annotation)
                || handlerMethod.getBeanType().isAnnotationPresent(annotation);
    }
}
