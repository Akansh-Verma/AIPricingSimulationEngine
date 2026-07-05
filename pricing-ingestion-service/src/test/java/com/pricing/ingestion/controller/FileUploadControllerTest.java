package com.pricing.ingestion.controller;

import com.pricing.common.dto.FileMetadataDTO;
import com.pricing.ingestion.config.SecurityConfig;
import com.pricing.ingestion.entity.FileStatus;
import com.pricing.ingestion.entity.FileType;
import com.pricing.ingestion.entity.PricingFile;
import com.pricing.ingestion.service.FileIngestionService;
import com.pricing.ingestion.service.PricingFileMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = FileUploadController.class)
@Import(SecurityConfig.class)
@AutoConfigureMockMvc(addFilters = false)
class FileUploadControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private com.pricing.auth.provider.JwtTokenProvider jwtTokenProvider;

    @MockBean
    private com.pricing.auth.filter.JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockBean
    private org.springframework.security.core.userdetails.UserDetailsService userDetailsService;

    @MockBean
    private FileIngestionService fileIngestionService;

    @MockBean
    private PricingFileMapper pricingFileMapper;

    @MockBean
    private com.pricing.ingestion.config.UploadRateLimiter uploadRateLimiter;

    @Test
    @WithMockUser(roles = "ANALYST")
    void upload_returnsMetadata() throws Exception {
        UUID id = UUID.randomUUID();
        PricingFile file = new PricingFile();
        file.setId(id);
        file.setFileName("triad_202406.csv");
        file.setType(FileType.TRIAD);
        file.setStatus(FileStatus.PARSED);
        file.setRowCount(10L);
        file.setUploadedAt(LocalDateTime.now());

        when(fileIngestionService.ingestFile(any(), eq("TRIAD"), any(), any(), any())).thenReturn(file);
        when(pricingFileMapper.toDto(file)).thenReturn(FileMetadataDTO.builder()
                .id(id)
                .fileName("triad_202406.csv")
                .type("TRIAD")
                .rowCount(10L)
                .status("PARSED")
                .build());

        MockMultipartFile multipart = new MockMultipartFile(
                "file", "triad_202406.csv", "text/csv", "x".getBytes());

        mockMvc.perform(multipart("/api/v1/files/upload")
                        .file(multipart)
                        .param("fileType", "TRIAD"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.rowCount").value(10));
    }
}
