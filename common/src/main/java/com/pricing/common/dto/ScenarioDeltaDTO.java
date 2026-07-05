package com.pricing.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScenarioDeltaDTO {

    private UUID id;
    private UUID baselineFileId;
    private UUID currentFileId;
    private DeltaSummaryDTO deltaSummary;
    private List<PricingDeltaDTO> topDeltaSegments;
    private List<PricingDeltaDTO> deltas;
    private LocalDateTime createdAt;
    private String createdBy;
}
