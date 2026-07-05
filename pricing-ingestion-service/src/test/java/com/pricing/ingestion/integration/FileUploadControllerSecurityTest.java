package com.pricing.ingestion.integration;

import com.pricing.auth.entity.User;
import com.pricing.auth.entity.UserRole;
import com.pricing.auth.provider.JwtTokenProvider;
import com.pricing.auth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("FileUploadController Security Tests")
class FileUploadControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private String analystToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();

        User analyst = User.builder()
                .username("analyst")
                .password(passwordEncoder.encode("analyst123"))
                .email("analyst@test.com")
                .role(UserRole.ANALYST)
                .enabled(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        analyst = userRepository.save(analyst);
        analystToken = generateToken(analyst);

        User admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .email("admin@test.com")
                .role(UserRole.ADMIN)
                .enabled(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        admin = userRepository.save(admin);
        adminToken = generateToken(admin);
    }

    private String generateToken(User user) {
        return jwtTokenProvider.generateAccessToken(
                user.getUsername(),
                user.getId().toString(),
                user.getRole().name()
        );
    }

    private MockMultipartFile validTriadFile() throws Exception {
        byte[] content = getClass().getClassLoader().getResourceAsStream("triad_202405.csv").readAllBytes();
        return new MockMultipartFile(
                "file",
                "triad_202405.csv",
                MediaType.TEXT_PLAIN_VALUE,
                content
        );
    }

    @Test
    @DisplayName("Should allow ANALYST to upload file")
    void testUploadFileWithAnalystRole() throws Exception {
        MockMultipartFile file = validTriadFile();

        mockMvc.perform(multipart("/api/v1/files/upload")
                .file(file)
                .param("fileType", "TRIAD")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + analystToken))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Should deny ADMIN from uploading file")
    void testUploadFileDenyAdminRole() throws Exception {
        MockMultipartFile file = validTriadFile();

        mockMvc.perform(multipart("/api/v1/files/upload")
                .file(file)
                .param("fileType", "TRIAD")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should deny unauthenticated user from uploading file")
    void testUploadFileWithoutAuthentication() throws Exception {
        MockMultipartFile file = validTriadFile();

        mockMvc.perform(multipart("/api/v1/files/upload")
                .file(file)
                .param("fileType", "TRIAD"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should allow ADMIN to delete file")
    void testDeleteFileWithAdminRole() throws Exception {
        UUID fileId = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/files/{id}", fileId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isNotFound()); // Not found because the file doesn't exist, but 404 means auth passed
    }

    @Test
    @DisplayName("Should deny ANALYST from deleting file")
    void testDeleteFileDenyAnalystRole() throws Exception {
        UUID fileId = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/files/{id}", fileId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + analystToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should deny unauthenticated user from deleting file")
    void testDeleteFileWithoutAuthentication() throws Exception {
        UUID fileId = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/files/{id}", fileId))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should allow ANALYST to compare scenarios")
    void testCompareWithAnalystRole() throws Exception {
        String compareJson = "{\"baselineFileId\":\"" + UUID.randomUUID() + "\",\"currentFileId\":\"" + UUID.randomUUID() + "\"}";

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/v1/scenarios/compare")
                .contentType(MediaType.APPLICATION_JSON)
                .content(compareJson)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + analystToken))
                .andExpect(status().isBadRequest()); // Bad request because files don't exist, but means auth passed
    }

    @Test
    @DisplayName("Should deny ADMIN from comparing scenarios")
    void testCompareDenyAdminRole() throws Exception {
        String compareJson = "{\"baselineFileId\":\"" + UUID.randomUUID() + "\",\"currentFileId\":\"" + UUID.randomUUID() + "\"}";

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/v1/scenarios/compare")
                .contentType(MediaType.APPLICATION_JSON)
                .content(compareJson)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should deny unauthenticated user from comparing scenarios")
    void testCompareWithoutAuthentication() throws Exception {
        String compareJson = "{\"baselineFileId\":\"" + UUID.randomUUID() + "\",\"currentFileId\":\"" + UUID.randomUUID() + "\"}";

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/v1/scenarios/compare")
                .contentType(MediaType.APPLICATION_JSON)
                .content(compareJson))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should accept valid JWT token format")
    void testValidTokenFormat() throws Exception {
        MockMultipartFile file = validTriadFile();

        mockMvc.perform(multipart("/api/v1/files/upload")
                .file(file)
                .param("fileType", "TRIAD")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + analystToken))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Should reject invalid JWT token format")
    void testInvalidTokenFormat() throws Exception {
        MockMultipartFile file = validTriadFile();

        mockMvc.perform(multipart("/api/v1/files/upload")
                .file(file)
                .param("fileType", "TRIAD")
                .header(HttpHeaders.AUTHORIZATION, "InvalidToken"))
                .andExpect(status().isUnauthorized());
    }
}
