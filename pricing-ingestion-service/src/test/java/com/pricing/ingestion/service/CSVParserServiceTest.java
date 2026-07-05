package com.pricing.ingestion.service;

import com.pricing.common.dto.CSVRecordDTO;
import com.pricing.common.exception.ValidationException;
import com.pricing.ingestion.entity.FileType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
class CSVParserServiceTest {

    private CSVParserService csvParserService;

    @BeforeEach
    void setUp() {
        csvParserService = new CSVParserService(new ValidationService());
    }

    @Test
    void parseTriadFile_validFile() throws Exception {
        try (InputStream in = resource("triad_202405.csv")) {
            List<CSVRecordDTO> records = csvParserService.parseTriadFile(in, "triad_202405.csv");
            assertThat(records).hasSize(100);
            assertThat(records.get(0).getSegmentId()).isEqualTo("SEG_001");
        }
    }

    @Test
    void parseTriadFile_invalidHeaders() throws Exception {
        String csv = "BAD_HEADER\nx,y\n";
        try (InputStream in = new java.io.ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8))) {
            assertThatThrownBy(() -> csvParserService.parseTriadFile(in, "triad_202406.csv"))
                    .isInstanceOf(ValidationException.class);
        }
    }

    @Test
    void parsePrfFile_validFile() throws Exception {
        try (InputStream in = resource("prf_202406.csv")) {
            List<CSVRecordDTO> records = csvParserService.parsePRFFile(in, "prf_202406.csv");
            assertThat(records).hasSize(100);
        }
    }

    private InputStream resource(String name) {
        return getClass().getClassLoader().getResourceAsStream(name);
    }
}
