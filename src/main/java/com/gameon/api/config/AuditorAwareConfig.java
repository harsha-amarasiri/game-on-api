package com.gameon.api.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;

import java.util.Optional;

@Configuration
public class AuditorAwareConfig implements AuditorAware<String> {
    @Override
    public Optional<String> getCurrentAuditor() {


        // Spring Security is not configured yet.  therefore no security context = > principal information available
        // Returning unauthenticated user.

        return Optional.of("unauthenticatedUser");

    }
}
