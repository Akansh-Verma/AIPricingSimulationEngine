package com.pricing.ingestion.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pricing.common.dto.CSVRecordDTO;
import com.pricing.common.dto.ValidationResult;
import com.pricing.common.exception.FileProcessingException;
import com.pricing.common.exception.ValidationException;
import com.pricing.ingestion.entity.FileStatus;
import com.pricing.ingestion.entity.FileType;
import com.pricing.ingestion.entity.PricingFile;
import com.pricing.ingestion.repository.PricingFileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
@RequiredArgsConstructor
public class FileIngestionService {

    private static final Pattern PERIOD_PATTERN = Pattern.compile(".*_(\\d{4})(\\d{2})\\.csv(\\.gz)?$", Pattern.CASE_INSENSITIVE);

    private final ValidationService validationService;
    private final CSVParserService csvParserService;
    private final PricingFileRepository pricingFileRepository;
    private final AuditService auditService;
    private final FileStorageService fileStorageService;
    private final ObjectMapper objectMapper;

    @Transactional
    public PricingFile ingestFile(MultipartFile file, String fileTypeParam, Integer month, Integer year, String uploadedBy) {
        Instant start = Instant.now();
        PricingFile pricingFile = new PricingFile();
        pricingFile.setFileName(file.getOriginalFilename());
        pricingFile.setUploadedBy(uploadedBy);
        pricingFile.setStatus(FileStatus.UPLOADED);

        try {
            ValidationResult validation = validationService.validateFileUpload(file);
            if (!validation.isPassed()) {
                auditService.logValidationError(file.getOriginalFilename(), validation.getErrors());
                throw new ValidationException("File upload validation failed", validation.getErrors());
            }

            FileType fileType = FileType.valueOf(fileTypeParam.trim().toUpperCase());
            pricingFile.setType(fileType);
            applyPeriodFromFilename(pricingFile, file.getOriginalFilename());
            if (month != null) {
                pricingFile.setMonth(month);
            }
            if (year != null) {
                pricingFile.setYear(year);
            }

            pricingFile = pricingFileRepository.save(pricingFile);
            String storagePath = fileStorageService.store(file, pricingFile.getId());

            List<CSVRecordDTO> records;
            try (var stream = file.getInputStream()) {
                records = csvParserService.parse(stream, file.getOriginalFilename(), fileType);
            }

            long parseMs = Duration.between(start, Instant.now()).toMillis();
            pricingFile.setRowCount((long) records.size());
            pricingFile.setStatus(FileStatus.PARSED);
            pricingFile.setParseMetadata(buildParseMetadata(validation, records.size(), parseMs, storagePath));
            pricingFile = pricingFileRepository.save(pricingFile);

            auditService.logFileUpload(pricingFile);
            log.info("Ingested file {} id={} rows={}", pricingFile.getFileName(), pricingFile.getId(), pricingFile.getRowCount());
            return pricingFile;
        } catch (ValidationException ex) {
            fail(pricingFile, ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("File ingestion failed for {}", file.getOriginalFilename(), ex);
            if (ex instanceof ValidationException validationException) {
                throw validationException;
            }
            fail(pricingFile, ex.getMessage());
            throw new FileProcessingException("Failed to ingest file", ex);
        }
    }

    private PricingFile fail(PricingFile pricingFile, String message) {
        pricingFile.setStatus(FileStatus.ERROR);
        pricingFile.setErrorMessage(message);
        if (pricingFile.getId() != null) {
            return pricingFileRepository.save(pricingFile);
        }
        return pricingFileRepository.save(pricingFile);
    }

    private void applyPeriodFromFilename(PricingFile pricingFile, String filename) {
        if (filename == null) {
            return;
        }
        Matcher matcher = PERIOD_PATTERN.matcher(filename);
        if (matcher.matches()) {
            pricingFile.setYear(Integer.parseInt(matcher.group(1)));
            pricingFile.setMonth(Integer.parseInt(matcher.group(2)));
        }
    }

    private String buildParseMetadata(ValidationResult validation, int rowCount, long parseMs, String storagePath) {
        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("headerValidation", "passed");
        metadata.put("rowCount", rowCount);
        metadata.put("parseTimeMs", parseMs);
        metadata.put("warnings", validation.getWarnings());
        metadata.put("storagePath", storagePath);
        try {
            return objectMapper.writeValueAsString(metadata);
        } catch (JsonProcessingException ex) {
            throw new FileProcessingException("Failed to serialize parse metadata", ex);
        }
    }

    public String resolveStoragePath(PricingFile file) {
        try {
            if (file.getParseMetadata() == null) {
                throw new FileProcessingException("No parse metadata for file " + file.getId());
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> meta = objectMapper.readValue(file.getParseMetadata(), Map.class);
            Object path = meta.get("storagePath");
            if (path == null) {
                throw new FileProcessingException("Storage path missing for file " + file.getId());
            }
            return path.toString();
        } catch (IOException ex) {
            throw new FileProcessingException("Failed to read storage path", ex);
        }
    }

    @Transactional
    public void deleteFile(java.util.UUID fileId) {
        PricingFile file = pricingFileRepository.findById(fileId)
                .orElseThrow(() -> new com.pricing.common.exception.ResourceNotFoundException("File not found: " + fileId));

        try {
            String storagePath = resolveStoragePath(file);
            fileStorageService.delete(storagePath);
            auditService.logFileDeletion(file);
            pricingFileRepository.deleteById(fileId);
            log.info("Deleted file {} with id={}", file.getFileName(), fileId);
        } catch (Exception ex) {
            log.error("Failed to delete file {}", fileId, ex);
            throw new FileProcessingException("Failed to delete file", ex);
        }
    }
}
