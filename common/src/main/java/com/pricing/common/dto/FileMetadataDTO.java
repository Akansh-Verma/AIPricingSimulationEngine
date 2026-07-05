package com.pricing.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileMetadataDTO {

    private UUID id;
    private String fileName;
    private String type;
    private Integer month;
    private Integer year;
    private Long rowCount;
    private String status;
    private LocalDateTime uploadedAt;
    private String uploadedBy;
    private String errorMessage;
    private ValidationSummaryDTO validationSummary;
}
