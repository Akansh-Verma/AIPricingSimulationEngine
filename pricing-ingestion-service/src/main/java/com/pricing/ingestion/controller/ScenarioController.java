package com.pricing.ingestion.controller;

import com.pricing.common.constants.PricingConstants;
import com.pricing.common.dto.CompareRequest;
import com.pricing.common.dto.PricingDeltaDTO;
import com.pricing.common.dto.ScenarioDeltaDTO;
import com.pricing.common.exception.ResourceNotFoundException;
import com.pricing.common.exception.ValidationException;
import com.pricing.ingestion.entity.PricingFile;
import com.pricing.ingestion.entity.ScenarioSnapshot;
import com.pricing.ingestion.repository.PricingFileRepository;
import com.pricing.ingestion.repository.ScenarioSnapshotRepository;
import com.pricing.ingestion.service.AuditService;
import com.pricing.ingestion.service.DeltaComputationService;
import com.pricing.ingestion.service.ScenarioMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/scenarios")
@RequiredArgsConstructor
@Tag(name = "Scenarios", description = "Month-over-month comparison APIs")
public class ScenarioController {

    private final PricingFileRepository pricingFileRepository;
    private final ScenarioSnapshotRepository scenarioSnapshotRepository;
    private final DeltaComputationService deltaComputationService;
    private final AuditService auditService;
    private final ScenarioMapper scenarioMapper;

    @PostMapping("/compare")
    @PreAuthorize("hasRole('ANALYST')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Compare baseline and current pricing files")
    @ApiResponse(responseCode = "201", description = "Scenario snapshot created")
    @ApiResponse(responseCode = "403", description = "Forbidden - requires ANALYST role")
    public ScenarioDeltaDTO compare(@Valid @RequestBody CompareRequest request) {
        PricingFile baseline = pricingFileRepository.findById(request.getBaselineFileId())
                .orElseThrow(() -> new ValidationException("Baseline file not found"));
        PricingFile current = pricingFileRepository.findById(request.getCurrentFileId())
                .orElseThrow(() -> new ValidationException("Current file not found"));

        ScenarioSnapshot snapshot = deltaComputationService.computeDeltas(
                baseline, current, PricingConstants.DEFAULT_USER);
        auditService.logComparison(snapshot, baseline.getId(), current.getId());
        return scenarioMapper.toDto(snapshot, false);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get scenario snapshot with full diff output")
    public ScenarioDeltaDTO getScenario(@PathVariable UUID id) {
        ScenarioSnapshot snapshot = scenarioSnapshotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Scenario not found: " + id));
        return scenarioMapper.toDto(snapshot, true);
    }

    @GetMapping("/{id}/delta")
    @Operation(summary = "Get per-segment delta details")
    public List<PricingDeltaDTO> getDeltas(@PathVariable UUID id) {
        ScenarioSnapshot snapshot = scenarioSnapshotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Scenario not found: " + id));
        return deltaComputationService.parseDeltas(snapshot);
    }
}
