package com.pricing.ingestion.service;

import com.pricing.common.dto.CSVRecordDTO;
import com.pricing.common.dto.PricingDeltaDTO;
import com.pricing.ingestion.entity.FileStatus;
import com.pricing.ingestion.entity.FileType;
import com.pricing.ingestion.entity.PricingFile;
import com.pricing.ingestion.integration.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
class DeltaComputationServiceTest extends AbstractIntegrationTest {

    @Autowired
    private FileIngestionService fileIngestionService;

    @Autowired
    private DeltaComputationService deltaComputationService;

    @Test
    void computeDeltas_detectsNewChangedRemoved() throws Exception {
        PricingFile baseline = ingestResource("triad_202405.csv", FileType.TRIAD);
        PricingFile current = ingestResource("triad_202406.csv", FileType.TRIAD);

        var snapshot = deltaComputationService.computeDeltas(baseline, current, "test");

        assertThat(snapshot.getNewRowCount()).isEqualTo(5);
        assertThat(snapshot.getChangedRowCount()).isEqualTo(10);
        assertThat(snapshot.getRemovedRowCount()).isEqualTo(0);

        List<PricingDeltaDTO> top = deltaComputationService.parseTopDeltas(snapshot);
        assertThat(top).isNotEmpty();
    }

    private PricingFile ingestResource(String name, FileType type) throws Exception {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(name)) {
            byte[] bytes = in.readAllBytes();
            org.springframework.mock.web.MockMultipartFile file =
                    new org.springframework.mock.web.MockMultipartFile(
                            "file", name, "text/csv", bytes);
            PricingFile saved = fileIngestionService.ingestFile(file, type.name(), null, null, "test");
            assertThat(saved.getStatus()).isEqualTo(FileStatus.PARSED);
            return saved;
        }
    }
}
