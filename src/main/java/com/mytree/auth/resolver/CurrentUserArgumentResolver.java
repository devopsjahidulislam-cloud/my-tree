package com.mytree.auth.resolver;

import com.mytree.auth.annotation.CurrentUser;
import com.mytree.common.exception.UnauthorizedException;
import com.mytree.users.entity.UserEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.MethodParameter;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * Argument resolver for @CurrentUser annotation.
 * 
 * Extracts the authenticated UserEntity from Spring Security context
 * and injects it into controller method parameters.
 */
@Slf4j
@Component
public class CurrentUserArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(CurrentUser.class) &&
               parameter.getParameterType().isAssignableFrom(UserEntity.class);
    }

    @Override
    public Object resolveArgument(
            @NonNull MethodParameter parameter,
            ModelAndViewContainer mavContainer,
            @NonNull NativeWebRequest webRequest,
            WebDataBinderFactory binderFactory
    ) {
        CurrentUser annotation = parameter.getParameterAnnotation(CurrentUser.class);
        boolean required = annotation == null || annotation.required();

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            if (required) {
                log.warn("❌ @CurrentUser: No authenticated user found");
                throw new UnauthorizedException("Authentication required");
            }
            return null;
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof UserEntity user) {
            log.debug("✅ @CurrentUser resolved: {}", user.getId());
            return user;
        }

        if (required) {
            log.warn("❌ @CurrentUser: Principal is not a UserEntity: {}", 
                    principal != null ? principal.getClass().getName() : "null");
            throw new UnauthorizedException("Authentication required");
        }

        return null;
    }
}
