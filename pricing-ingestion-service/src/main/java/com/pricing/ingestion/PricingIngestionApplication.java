package com.pricing.ingestion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.pricing")
public class PricingIngestionApplication {

    public static void main(String[] args) {
        SpringApplication.run(PricingIngestionApplication.class, args);
    }
}
