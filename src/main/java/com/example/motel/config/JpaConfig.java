package com.example.motel.config;

import com.example.motel.dto.user.CurrentUserDto;
import com.example.motel.service.IAuthenticationFacade;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.Optional;

@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaConfig {

    @Bean
    public AuditorAware<String> auditorProvider(IAuthenticationFacade authenticationFacade) {
        return () -> {
            try {
                CurrentUserDto user = authenticationFacade.getCurrentUser();
                return Optional.ofNullable(user.getUsername());
            } catch (Exception e) {
                return Optional.of("system");
            }
        };
    }
}
