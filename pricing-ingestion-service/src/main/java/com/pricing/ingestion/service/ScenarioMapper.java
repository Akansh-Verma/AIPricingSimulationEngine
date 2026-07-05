package com.pricing.ingestion.service;

import com.pricing.common.dto.DeltaSummaryDTO;
import com.pricing.common.dto.ScenarioDeltaDTO;
import com.pricing.ingestion.entity.ScenarioSnapshot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ScenarioMapper {

    private final DeltaComputationService deltaComputationService;

    public ScenarioDeltaDTO toDto(ScenarioSnapshot snapshot, boolean includeAllDeltas) {
        DeltaSummaryDTO summary = DeltaSummaryDTO.builder()
                .newRows(snapshot.getNewRowCount() != null ? snapshot.getNewRowCount() : 0)
                .changedRows(snapshot.getChangedRowCount() != null ? snapshot.getChangedRowCount() : 0)
                .removedRows(snapshot.getRemovedRowCount() != null ? snapshot.getRemovedRowCount() : 0)
                .build();

        ScenarioDeltaDTO.ScenarioDeltaDTOBuilder builder = ScenarioDeltaDTO.builder()
                .id(snapshot.getId())
                .baselineFileId(snapshot.getBaselineFile().getId())
                .currentFileId(snapshot.getCurrentFile().getId())
                .deltaSummary(summary)
                .topDeltaSegments(deltaComputationService.parseTopDeltas(snapshot))
                .createdAt(snapshot.getCreatedAt())
                .createdBy(snapshot.getCreatedBy());

        if (includeAllDeltas) {
            builder.deltas(deltaComputationService.parseDeltas(snapshot));
        }

        return builder.build();
    }
}
