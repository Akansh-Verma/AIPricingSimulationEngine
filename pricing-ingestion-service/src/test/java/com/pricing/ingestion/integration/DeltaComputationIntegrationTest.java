package com.pricing.ingestion.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class DeltaComputationIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void compareFiles_createsScenarioWithExpectedCounts() throws Exception {
        String baselineId = upload("triad_202405.csv");
        String currentId = upload("triad_202406.csv");

        String body = """
                {"baselineFileId":"%s","currentFileId":"%s"}
                """.formatted(baselineId, currentId);

        mockMvc.perform(post("/api/v1/scenarios/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
                        .header("Authorization", analystAuthorizationHeader()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.deltaSummary.newRows").value(5))
                .andExpect(jsonPath("$.deltaSummary.changedRows").value(10))
                .andExpect(jsonPath("$.deltaSummary.removedRows").value(0))
                .andExpect(jsonPath("$.topDeltaSegments").isArray());
    }

    private String upload(String resource) throws Exception {
        byte[] content = getClass().getClassLoader().getResourceAsStream(resource).readAllBytes();
        MockMultipartFile file = new MockMultipartFile("file", resource, "text/csv", content);
        String response = mockMvc.perform(multipart("/api/v1/files/upload")
                        .file(file)
                        .param("fileType", "TRIAD")
                        .header("Authorization", analystAuthorizationHeader()))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return response.split("\"id\":\"")[1].split("\"")[0];
    }
}
