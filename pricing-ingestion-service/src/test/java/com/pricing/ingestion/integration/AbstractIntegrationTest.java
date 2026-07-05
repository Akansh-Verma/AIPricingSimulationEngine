package com.pricing.ingestion.integration;

import com.pricing.auth.provider.JwtTokenProvider;
import com.pricing.ingestion.config.TestUploadRateLimiterConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestUploadRateLimiterConfig.class)
public abstract class AbstractIntegrationTest {

    @Autowired
    protected JwtTokenProvider jwtTokenProvider;

    protected String analystAuthorizationHeader() {
        return "Bearer " + jwtTokenProvider.generateAccessToken("analyst", "1", "ANALYST");
    }

    protected HttpHeaders analystAuthHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, analystAuthorizationHeader());
        return headers;
    }
}
