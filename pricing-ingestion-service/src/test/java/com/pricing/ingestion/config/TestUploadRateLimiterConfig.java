package com.pricing.ingestion.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

@TestConfiguration
@Profile("test")
public class TestUploadRateLimiterConfig {

    @Bean
    @Primary
    public UploadRateLimiter permissiveUploadRateLimiter() {
        return new UploadRateLimiter(10_000);
    }
}
