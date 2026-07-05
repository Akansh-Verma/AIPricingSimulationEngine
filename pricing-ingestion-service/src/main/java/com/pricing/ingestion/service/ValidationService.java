package com.pricing.ingestion.service;

import com.pricing.common.constants.PricingConstants;
import com.pricing.common.dto.ValidationResult;
import com.pricing.ingestion.entity.FileType;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class ValidationService {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "text/csv",
            "application/csv",
            "text/plain",
            "application/octet-stream",
            "application/gzip",
            "application/x-gzip"
    );

    public ValidationResult validateFileUpload(MultipartFile file) {
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        if (file == null || file.isEmpty()) {
            errors.add("File is required");
            return ValidationResult.builder().passed(false).errors(errors).warnings(warnings).build();
        }

        if (file.getSize() > PricingConstants.MAX_FILE_SIZE_BYTES) {
            errors.add("File size exceeds maximum of 500MB");
        }

        String contentType = file.getContentType();
        if (contentType != null && !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            warnings.add("Unexpected MIME type: " + contentType + "; proceeding if extension is valid");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase(Locale.ROOT).matches(".*_\\d{6}\\.csv(\\.gz)?$")) {
            errors.add("Filename must match pattern *_YYYYMM.csv or *_YYYYMM.csv.gz (e.g. triad_202406.csv)");
        }

        return ValidationResult.builder()
                .passed(errors.isEmpty())
                .errors(errors)
                .warnings(warnings)
                .build();
    }

    public boolean validateCSVHeaders(Set<String> headers, FileType type) {
        String[] expected = type == FileType.TRIAD ? PricingConstants.TRIAD_HEADERS : PricingConstants.PRF_HEADERS;
        Set<String> normalized = headers.stream()
                .map(this::normalizeHeader)
                .collect(Collectors.toSet());
        return Arrays.stream(expected).allMatch(normalized::contains);
    }

    private String normalizeHeader(String header) {
        return header.trim().toUpperCase(Locale.ROOT)
                .replace("%", "")
                .replace(" ", "_")
                .replace("(", "")
                .replace(")", "");
    }
}
