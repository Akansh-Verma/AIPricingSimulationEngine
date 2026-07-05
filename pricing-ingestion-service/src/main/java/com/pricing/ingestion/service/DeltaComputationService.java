package com.pricing.ingestion.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pricing.common.constants.PricingConstants;
import com.pricing.common.dto.CSVRecordDTO;
import com.pricing.common.dto.PricingDeltaDTO;
import com.pricing.common.exception.ValidationException;
import com.pricing.ingestion.entity.FileType;
import com.pricing.ingestion.entity.PricingFile;
import com.pricing.ingestion.entity.ScenarioSnapshot;
import com.pricing.ingestion.repository.ScenarioSnapshotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class DeltaComputationService {

    private final CSVParserService csvParserService;
    private final FileIngestionService fileIngestionService;
    private final FileStorageService fileStorageService;
    private final ScenarioSnapshotRepository scenarioSnapshotRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public ScenarioSnapshot computeDeltas(PricingFile baseline, PricingFile current, String createdBy) {
        if (baseline.getType() != current.getType()) {
            throw new ValidationException("Baseline and current files must be the same type");
        }
        if (baseline.getStatus() != com.pricing.ingestion.entity.FileStatus.PARSED
                || current.getStatus() != com.pricing.ingestion.entity.FileStatus.PARSED) {
            throw new ValidationException("Both files must be in PARSED status");
        }

        FileType type = baseline.getType();
        Map<String, CSVRecordDTO> baselineMap = loadRecords(baseline, type);
        Map<String, CSVRecordDTO> currentMap = loadRecords(current, type);

        List<PricingDeltaDTO> allDeltas = new ArrayList<>();
        long newCount = 0;
        long changedCount = 0;
        long removedCount = 0;

        for (String segmentId : currentMap.keySet()) {
            if (!baselineMap.containsKey(segmentId)) {
                newCount++;
                allDeltas.add(PricingDeltaDTO.builder()
                        .segmentId(segmentId)
                        .changeType("NEW")
                        .build());
            }
        }

        for (String segmentId : baselineMap.keySet()) {
            if (!currentMap.containsKey(segmentId)) {
                removedCount++;
                allDeltas.add(PricingDeltaDTO.builder()
                        .segmentId(segmentId)
                        .changeType("REMOVED")
                        .build());
            }
        }

        for (String segmentId : baselineMap.keySet()) {
            CSVRecordDTO oldRecord = baselineMap.get(segmentId);
            CSVRecordDTO newRecord = currentMap.get(segmentId);
            if (newRecord == null) {
                continue;
            }
            List<PricingDeltaDTO> fieldDeltas = compareRecords(segmentId, oldRecord, newRecord);
            if (!fieldDeltas.isEmpty()) {
                changedCount++;
                allDeltas.addAll(fieldDeltas);
            }
        }

        List<PricingDeltaDTO> topSegments = allDeltas.stream()
                .filter(d -> d.getAbsoluteChange() != null)
                .sorted(Comparator.comparing(PricingDeltaDTO::getAbsoluteChange).reversed())
                .limit(PricingConstants.TOP_DELTA_SEGMENTS)
                .toList();

        ScenarioSnapshot snapshot = new ScenarioSnapshot();
        snapshot.setBaselineFile(baseline);
        snapshot.setCurrentFile(current);
        snapshot.setNewRowCount(newCount);
        snapshot.setChangedRowCount(changedCount);
        snapshot.setRemovedRowCount(removedCount);
        snapshot.setCreatedBy(createdBy);
        snapshot.setDeltaJSON(serializeDeltaPayload(allDeltas, topSegments));

        ScenarioSnapshot saved = scenarioSnapshotRepository.save(snapshot);
        log.info("Scenario {} created: new={}, changed={}, removed={}",
                saved.getId(), newCount, changedCount, removedCount);
        return saved;
    }

    public List<PricingDeltaDTO> parseDeltas(ScenarioSnapshot snapshot) {
        try {
            Map<String, Object> payload = objectMapper.readValue(snapshot.getDeltaJSON(), new TypeReference<>() {});
            @SuppressWarnings("unchecked")
            List<PricingDeltaDTO> deltas = objectMapper.convertValue(payload.get("deltas"), new TypeReference<>() {});
            return deltas != null ? deltas : List.of();
        } catch (IOException ex) {
            throw new ValidationException("Failed to parse delta JSON");
        }
    }

    public List<PricingDeltaDTO> parseTopDeltas(ScenarioSnapshot snapshot) {
        try {
            Map<String, Object> payload = objectMapper.readValue(snapshot.getDeltaJSON(), new TypeReference<>() {});
            @SuppressWarnings("unchecked")
            List<PricingDeltaDTO> top = objectMapper.convertValue(payload.get("topDeltaSegments"), new TypeReference<>() {});
            return top != null ? top : List.of();
        } catch (IOException ex) {
            throw new ValidationException("Failed to parse top delta JSON");
        }
    }

    private Map<String, CSVRecordDTO> loadRecords(PricingFile file, FileType type) {
        try {
            String path = fileIngestionService.resolveStoragePath(file);
            try (InputStream in = fileStorageService.open(path)) {
                List<CSVRecordDTO> records = csvParserService.parse(in, file.getFileName(), type);
                return records.stream()
                        .collect(Collectors.toMap(
                                CSVRecordDTO::getSegmentId,
                                r -> r,
                                (a, b) -> b,
                                LinkedHashMap::new));
            }
        } catch (IOException ex) {
            throw new com.pricing.common.exception.FileProcessingException("Failed to load file for comparison", ex);
        }
    }

    private List<PricingDeltaDTO> compareRecords(String segmentId, CSVRecordDTO oldRecord, CSVRecordDTO newRecord) {
        List<PricingDeltaDTO> deltas = new ArrayList<>();
        Map<String, String> oldFields = oldRecord.asComparableFields();
        Map<String, String> newFields = newRecord.asComparableFields();

        for (String field : oldFields.keySet()) {
            String oldVal = oldFields.get(field);
            String newVal = newFields.get(field);
            if (Objects.equals(oldVal, newVal)) {
                continue;
            }
            BigDecimal percentChange = null;
            BigDecimal absoluteChange = null;
            if (isNumeric(oldVal) && isNumeric(newVal)) {
                BigDecimal oldNum = new BigDecimal(oldVal);
                BigDecimal newNum = new BigDecimal(newVal);
                absoluteChange = newNum.subtract(oldNum).abs();
                if (oldNum.compareTo(BigDecimal.ZERO) != 0) {
                    percentChange = newNum.subtract(oldNum)
                            .divide(oldNum, MathContext.DECIMAL64)
                            .multiply(BigDecimal.valueOf(100))
                            .setScale(4, RoundingMode.HALF_UP);
                }
            }
            deltas.add(PricingDeltaDTO.builder()
                    .segmentId(segmentId)
                    .changeType("CHANGED")
                    .field(field)
                    .oldValue(oldVal)
                    .newValue(newVal)
                    .percentChange(percentChange)
                    .absoluteChange(absoluteChange)
                    .build());
        }
        return deltas;
    }

    private boolean isNumeric(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }
        try {
            new BigDecimal(value);
            return true;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    private String serializeDeltaPayload(List<PricingDeltaDTO> deltas, List<PricingDeltaDTO> topSegments) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("deltas", deltas);
        payload.put("topDeltaSegments", topSegments);
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException ex) {
            throw new ValidationException("Failed to serialize deltas");
        }
    }
}
