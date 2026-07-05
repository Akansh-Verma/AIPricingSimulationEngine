package com.pricing.ingestion.service;

import com.pricing.common.dto.ValidationResult;
import com.pricing.ingestion.entity.FileType;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ValidationServiceTest {

    private final ValidationService validationService = new ValidationService();

    @Test
    void validateFileUpload_valid() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "triad_202406.csv", "text/csv", "a,b".getBytes());
        ValidationResult result = validationService.validateFileUpload(file);
        assertThat(result.isPassed()).isTrue();
    }

    @Test
    void validateFileUpload_invalidName() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "bad.csv", "text/csv", "a,b".getBytes());
        ValidationResult result = validationService.validateFileUpload(file);
        assertThat(result.isPassed()).isFalse();
    }

    @Test
    void validateCSVHeaders_triad() {
        assertThat(validationService.validateCSVHeaders(Set.of(
                "SEGMENT_ID", "PRODUCT_CODE", "INTEREST_RATE", "MARGIN_BP", "EFFECTIVE_DATE", "STATUS"), FileType.TRIAD))
                .isTrue();
    }
}
