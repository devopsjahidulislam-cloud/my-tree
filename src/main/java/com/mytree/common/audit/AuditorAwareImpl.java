package com.mytree.common.audit;

import com.mytree.users.entity.UserEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Auditor Aware Implementation
 * 
 * Provides the current user ID for JPA auditing (@CreatedBy, @LastModifiedBy).
 * 
 * Returns:
 * - User's UUID string if authenticated
 * - "SYSTEM" for unauthenticated operations (background jobs, etc.)
 * 
 * @author MyTree Team
 * @since 1.0.0
 */
@Slf4j
@Component
public class AuditorAwareImpl implements AuditorAware<String> {

    private static final String SYSTEM_USER = "SYSTEM";

    @Override
    public Optional<String> getCurrentAuditor() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication == null || !authentication.isAuthenticated()) {
                return Optional.of(SYSTEM_USER);
            }

            Object principal = authentication.getPrincipal();
            
            if (principal instanceof UserEntity user) {
                return Optional.of(user.getId().toString());
            }

            // For anonymous users (e.g., "anonymousUser")
            if (principal instanceof String principalStr) {
                if ("anonymousUser".equals(principalStr)) {
                    return Optional.of(SYSTEM_USER);
                }
                return Optional.of(principalStr);
            }

            return Optional.of(SYSTEM_USER);
            
        } catch (Exception e) {
            log.warn("Failed to get current auditor: {}", e.getMessage());
            return Optional.of(SYSTEM_USER);
        }
    }
}
