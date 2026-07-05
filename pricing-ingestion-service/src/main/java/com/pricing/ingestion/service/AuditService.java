package com.pricing.ingestion.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pricing.common.constants.PricingConstants;
import com.pricing.ingestion.entity.AuditLog;
import com.pricing.ingestion.entity.PricingFile;
import com.pricing.ingestion.entity.ScenarioSnapshot;
import com.pricing.ingestion.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    public AuditLog logFileUpload(PricingFile pricingFile) {
        Map<String, Object> description = new LinkedHashMap<>();
        description.put("fileName", pricingFile.getFileName());
        description.put("fileType", pricingFile.getType());
        description.put("rowCount", pricingFile.getRowCount());
        description.put("status", pricingFile.getStatus());
        return save("PricingFile", pricingFile.getId(), "UPLOAD", currentUser(), description);
    }

    public AuditLog logComparison(ScenarioSnapshot snapshot, UUID baselineId, UUID currentId) {
        Map<String, Object> description = new LinkedHashMap<>();
        description.put("baselineId", baselineId);
        description.put("currentId", currentId);
        description.put("newRowCount", snapshot.getNewRowCount());
        description.put("changedRowCount", snapshot.getChangedRowCount());
        description.put("removedRowCount", snapshot.getRemovedRowCount());
        return save("ScenarioSnapshot", snapshot.getId(), "COMPARE", currentUser(), description);
    }

    public AuditLog logValidationError(String fileName, List<String> errors) {
        Map<String, Object> description = new LinkedHashMap<>();
        description.put("fileName", fileName);
        description.put("errors", errors);
        return save("PricingFile", null, "VALIDATION_FAILED", currentUser(), description);
    }

    public AuditLog logFileDeletion(PricingFile pricingFile) {
        Map<String, Object> description = new LinkedHashMap<>();
        description.put("fileName", pricingFile.getFileName());
        description.put("fileType", pricingFile.getType());
        description.put("rowCount", pricingFile.getRowCount());
        return save("PricingFile", pricingFile.getId(), "DELETE", currentUser(), description);
    }

    private AuditLog save(String entityType, UUID entityId, String action, String user, Map<String, Object> description) {
        AuditLog auditLog = new AuditLog();
        auditLog.setEntityType(entityType);
        auditLog.setEntityId(entityId);
        auditLog.setAction(action);
        auditLog.setUser(user);
        auditLog.setChangeDescription(toJson(description));
        AuditLog saved = auditLogRepository.save(auditLog);
        log.debug("Audit log {} action={} entityType={}", saved.getId(), action, entityType);
        return saved;
    }

    private String currentUser() {
        return PricingConstants.DEFAULT_USER;
    }

    private String toJson(Map<String, Object> map) {
        try {
            return objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException ex) {
            log.warn("Failed to serialize audit description", ex);
            return map.toString();
        }
    }
}
