package com.pricing.ingestion.integration;

import com.pricing.ingestion.entity.FileStatus;
import com.pricing.ingestion.repository.AuditLogRepository;
import com.pricing.ingestion.repository.PricingFileRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class FileIngestionIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PricingFileRepository pricingFileRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Test
    void uploadTriadFile_success() throws Exception {
        byte[] content = getClass().getClassLoader().getResourceAsStream("triad_202405.csv").readAllBytes();
        MockMultipartFile file = new MockMultipartFile("file", "triad_202405.csv", "text/csv", content);

        mockMvc.perform(multipart("/api/v1/files/upload")
                        .file(file)
                        .param("fileType", "TRIAD")
                        .header("Authorization", analystAuthorizationHeader()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rowCount").value(100))
                .andExpect(jsonPath("$.status").value("PARSED"));

        assertThat(pricingFileRepository.count()).isEqualTo(1);
        assertThat(auditLogRepository.count()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void uploadInvalidHeaders_returnsBadRequest() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "triad_202406.csv", "text/csv", "BAD\n1,2\n".getBytes());

        mockMvc.perform(multipart("/api/v1/files/upload")
                        .file(file)
                        .param("fileType", "TRIAD")
                        .header("Authorization", analystAuthorizationHeader()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));
    }

    @Test
    void getFileById_success() throws Exception {
        byte[] content = getClass().getClassLoader().getResourceAsStream("triad_202405.csv").readAllBytes();
        MockMultipartFile file = new MockMultipartFile("file", "triad_202405.csv", "text/csv", content);
        String response = mockMvc.perform(multipart("/api/v1/files/upload")
                        .file(file)
                        .param("fileType", "TRIAD")
                        .header("Authorization", analystAuthorizationHeader()))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        String id = response.split("\"id\":\"")[1].split("\"")[0];
        mockMvc.perform(get("/api/v1/files/{id}", id)
                        .header("Authorization", analystAuthorizationHeader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName").value("triad_202405.csv"));
    }
}
