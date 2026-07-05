package com.pricing.ingestion.service;

import com.pricing.common.constants.PricingConstants;
import com.pricing.common.dto.CSVRecordDTO;
import com.pricing.common.exception.ValidationException;
import com.pricing.ingestion.entity.FileType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CSVParserService {

    private final ValidationService validationService;

    public CSVParserService(ValidationService validationService) {
        this.validationService = validationService;
    }

    public List<CSVRecordDTO> parseTriadFile(InputStream fileStream, String fileName) throws IOException {
        return parse(fileStream, fileName, FileType.TRIAD, this::mapTriadRecord);
    }

    public List<CSVRecordDTO> parsePRFFile(InputStream fileStream, String fileName) throws IOException {
        return parse(fileStream, fileName, FileType.PRF, this::mapPrfRecord);
    }

    public List<CSVRecordDTO> parse(InputStream fileStream, String fileName, FileType type) throws IOException {
        return type == FileType.TRIAD
                ? parseTriadFile(fileStream, fileName)
                : parsePRFFile(fileStream, fileName);
    }

    private List<CSVRecordDTO> parse(
            InputStream fileStream,
            String fileName,
            FileType type,
            RecordMapper mapper) throws IOException {
        try (InputStream decompressed = StreamUtils.maybeDecompress(fileStream, fileName);
             InputStreamReader reader = new InputStreamReader(decompressed, StandardCharsets.UTF_8);
             CSVParser parser = CSVFormat.DEFAULT.builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setIgnoreHeaderCase(true)
                     .setTrim(true)
                     .build()
                     .parse(reader)) {

            Map<String, Integer> headerMap = parser.getHeaderMap();
            if (!validationService.validateCSVHeaders(headerMap.keySet(), type)) {
                throw new ValidationException("CSV headers do not match expected schema for " + type);
            }

            List<CSVRecordDTO> records = new ArrayList<>();
            List<String> errors = new ArrayList<>();
            long rowNumber = 1;

            for (CSVRecord record : parser) {
                rowNumber++;
                try {
                    records.add(mapper.map(record, normalizeHeaderMap(headerMap)));
                } catch (Exception ex) {
                    errors.add("Row " + rowNumber + ": " + ex.getMessage());
                }
                if (rowNumber % 1000 == 0) {
                    log.debug("Parsed {} rows for {}", rowNumber, fileName);
                }
            }

            if (records.isEmpty() && !errors.isEmpty()) {
                throw new ValidationException("CSV parsing failed", errors);
            }

            long totalAttempted = records.size() + errors.size();
            if (totalAttempted > 0) {
                double errorRate = (double) errors.size() / totalAttempted;
                if (errorRate > PricingConstants.PARSE_ERROR_THRESHOLD) {
                    throw new ValidationException(
                            String.format("More than %.0f%% of rows failed validation", PricingConstants.PARSE_ERROR_THRESHOLD * 100),
                            errors);
                }
            }

            if (!errors.isEmpty()) {
                log.warn("Parsed {} with {} row warnings", fileName, errors.size());
            }

            return records;
        }
    }

    private Map<String, String> normalizeHeaderMap(Map<String, Integer> headerMap) {
        return headerMap.keySet().stream()
                .collect(Collectors.toMap(
                        h -> normalizeHeader(h),
                        h -> h,
                        (a, b) -> a));
    }

    private String normalizeHeader(String header) {
        return header.trim().toUpperCase(Locale.ROOT)
                .replace("%", "")
                .replace(" ", "_")
                .replace("(", "")
                .replace(")", "");
    }

    private CSVRecordDTO mapTriadRecord(CSVRecord record, Map<String, String> headers) {
        String segmentId = required(record, headers, "SEGMENT_ID").toUpperCase(Locale.ROOT);
        String productCode = required(record, headers, "PRODUCT_CODE").toUpperCase(Locale.ROOT);
        BigDecimal interestRate = parseDecimal(required(record, headers, "INTEREST_RATE"), "INTEREST_RATE");
        if (interestRate.compareTo(BigDecimal.ZERO) < 0 || interestRate.compareTo(new BigDecimal("100")) > 0) {
            throw new ValidationException("INTEREST_RATE must be between 0 and 100");
        }
        Integer marginBp = parseInteger(required(record, headers, "MARGIN_BP"), "MARGIN_BP");
        if (marginBp < 0) {
            throw new ValidationException("MARGIN_BP must be >= 0");
        }
        LocalDate effectiveDate = parseDate(required(record, headers, "EFFECTIVE_DATE"));
        String status = validateStatus(required(record, headers, "STATUS"));

        return CSVRecordDTO.builder()
                .segmentId(segmentId)
                .productCode(productCode)
                .interestRate(interestRate)
                .marginBp(marginBp)
                .effectiveDate(effectiveDate)
                .status(status)
                .build();
    }

    private CSVRecordDTO mapPrfRecord(CSVRecord record, Map<String, String> headers) {
        String segmentId = required(record, headers, "SEGMENT_ID").toUpperCase(Locale.ROOT);
        String riskCategory = required(record, headers, "RISK_CATEGORY").toUpperCase(Locale.ROOT);
        BigDecimal pd = parseDecimal(required(record, headers, "PROBABILITY_OF_DEFAULT"), "PROBABILITY_OF_DEFAULT");
        BigDecimal lgd = parseDecimal(required(record, headers, "LOSS_GIVEN_DEFAULT"), "LOSS_GIVEN_DEFAULT");
        BigDecimal ead = parseDecimal(required(record, headers, "EXPOSURE_AT_DEFAULT"), "EXPOSURE_AT_DEFAULT");
        validatePercent(pd, "PROBABILITY_OF_DEFAULT");
        validatePercent(lgd, "LOSS_GIVEN_DEFAULT");
        if (ead.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("EXPOSURE_AT_DEFAULT must be >= 0");
        }
        LocalDate effectiveDate = parseDate(required(record, headers, "EFFECTIVE_DATE"));
        String status = validateStatus(required(record, headers, "STATUS"));

        return CSVRecordDTO.builder()
                .segmentId(segmentId)
                .riskCategory(riskCategory)
                .probabilityOfDefault(pd)
                .lossGivenDefault(lgd)
                .exposureAtDefault(ead)
                .effectiveDate(effectiveDate)
                .status(status)
                .build();
    }

    private void validatePercent(BigDecimal value, String field) {
        if (value.compareTo(BigDecimal.ZERO) < 0 || value.compareTo(new BigDecimal("100")) > 0) {
            throw new ValidationException(field + " must be between 0 and 100");
        }
    }

    private String required(CSVRecord record, Map<String, String> headers, String canonical) {
        String header = headers.get(canonical);
        if (header == null) {
            throw new ValidationException("CSV header '" + canonical + "' not found");
        }
        String value = record.get(header);
        if (value == null || value.isBlank()) {
            throw new ValidationException(canonical + " must not be null or blank");
        }
        return value.trim();
    }

    private BigDecimal parseDecimal(String value, String field) {
        try {
            return new BigDecimal(value.trim().replace("%", ""));
        } catch (NumberFormatException ex) {
            throw new ValidationException(field + " must be numeric");
        }
    }

    private Integer parseInteger(String value, String field) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            throw new ValidationException(field + " must be an integer");
        }
    }

    private LocalDate parseDate(String value) {
        String trimmed = value.trim();
        try {
            if (trimmed.length() == 8 && trimmed.chars().allMatch(Character::isDigit)) {
                return LocalDate.parse(trimmed, java.time.format.DateTimeFormatter.BASIC_ISO_DATE);
            }
            return LocalDate.parse(trimmed);
        } catch (DateTimeParseException ex) {
            throw new ValidationException("EFFECTIVE_DATE must be a valid ISO8601 date");
        }
    }

    private String validateStatus(String status) {
        String normalized = status.trim().toUpperCase(Locale.ROOT);
        if (!Set.of("ACTIVE", "INACTIVE").contains(normalized)) {
            throw new ValidationException("STATUS must be ACTIVE or INACTIVE");
        }
        return normalized;
    }

    @FunctionalInterface
    private interface RecordMapper {
        CSVRecordDTO map(CSVRecord record, Map<String, String> headers);
    }
}
