package com.ringivo.config;

import com.ringivo.util.TenantContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;

import java.util.Optional;

@Configuration
public class AuditConfig {

    @Bean
    AuditorAware<String> auditorAware() {
        return () -> Optional.ofNullable(TenantContext.userEmail()).or(() -> Optional.of("system"));
    }
}
