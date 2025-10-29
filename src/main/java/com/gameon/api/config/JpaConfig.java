package com.gameon.api.config;

import com.gameon.api.repository.SoftDeleteAwareRepositoryImpl;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;


@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorAwareConfig")
@EnableJpaRepositories(
        basePackages = "com.gameon.api.repository",
        repositoryBaseClass = SoftDeleteAwareRepositoryImpl.class
)
public class JpaConfig {
}
