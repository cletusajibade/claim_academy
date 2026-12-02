package com.claimacademy.petnamer;

import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Where conversations are stored. In memory here: simple, but lost on restart and not shared
 * between servers. The Task Manager (Wednesday) stores them in its database instead.
 */
@Configuration
public class MemoryConfig {

    @Bean
    public SessionService sessionService() {
        return DefaultSessionService.builder()
                .sessionRepository(InMemorySessionRepository.builder().build())
                .build();
    }
}
