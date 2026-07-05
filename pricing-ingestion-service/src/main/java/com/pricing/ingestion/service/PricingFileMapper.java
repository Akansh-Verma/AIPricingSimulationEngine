package com.pricing.ingestion.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pricing.common.dto.FileMetadataDTO;
import com.pricing.common.dto.ValidationSummaryDTO;
import com.pricing.ingestion.entity.PricingFile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class PricingFileMapper {

    private final ObjectMapper objectMapper;

    public FileMetadataDTO toDto(PricingFile file) {
        ValidationSummaryDTO summary = ValidationSummaryDTO.builder()
                .passed(file.getStatus() != com.pricing.ingestion.entity.FileStatus.ERROR)
                .warnings(extractWarnings(file))
                .parseTime(extractParseTime(file))
                .build();

        return FileMetadataDTO.builder()
                .id(file.getId())
                .fileName(file.getFileName())
                .type(file.getType() != null ? file.getType().name() : null)
                .month(file.getMonth())
                .year(file.getYear())
                .rowCount(file.getRowCount())
                .status(file.getStatus() != null ? file.getStatus().name() : null)
                .uploadedAt(file.getUploadedAt())
                .uploadedBy(file.getUploadedBy())
                .errorMessage(file.getErrorMessage())
                .validationSummary(summary)
                .build();
    }

    @SuppressWarnings("unchecked")
    private List<String> extractWarnings(PricingFile file) {
        try {
            if (file.getParseMetadata() == null) {
                return List.of();
            }
            Map<String, Object> meta = objectMapper.readValue(file.getParseMetadata(), new TypeReference<>() {});
            Object warnings = meta.get("warnings");
            if (warnings instanceof List<?> list) {
                return list.stream().map(Object::toString).toList();
            }
        } catch (Exception ignored) {
            // ignore
        }
        return List.of();
    }

    private String extractParseTime(PricingFile file) {
        try {
            if (file.getParseMetadata() == null) {
                return null;
            }
            Map<String, Object> meta = objectMapper.readValue(file.getParseMetadata(), new TypeReference<>() {});
            Object ms = meta.get("parseTimeMs");
            if (ms != null) {
                return (Double.parseDouble(ms.toString()) / 1000.0) + "s";
            }
        } catch (Exception ignored) {
            // ignore
        }
        return null;
    }
}
