package com.pricing.ingestion.controller;

import com.pricing.common.constants.PricingConstants;
import com.pricing.common.dto.FileMetadataDTO;
import com.pricing.ingestion.config.UploadRateLimiter;
import com.pricing.ingestion.entity.PricingFile;
import com.pricing.ingestion.service.FileIngestionService;
import com.pricing.ingestion.service.PricingFileMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
@Tag(name = "Files", description = "Pricing file upload APIs")
public class FileUploadController {

    private final FileIngestionService fileIngestionService;
    private final PricingFileMapper pricingFileMapper;
    private final UploadRateLimiter uploadRateLimiter;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ANALYST')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Upload Triad or PRF CSV file")
    @ApiResponse(responseCode = "201", description = "File uploaded and parsed")
    @ApiResponse(responseCode = "400", description = "Validation error")
    @ApiResponse(responseCode = "403", description = "Forbidden - requires ANALYST role")
    public FileMetadataDTO upload(
            @Parameter(description = "CSV file") @RequestParam("file") MultipartFile file,
            @Parameter(description = "TRIAD or PRF") @RequestParam("fileType") @NotBlank String fileType,
            @RequestParam(value = "month", required = false) Integer month,
            @RequestParam(value = "year", required = false) Integer year,
            @RequestParam(value = "uploadedBy", required = false) String uploadedBy) {

        String user = uploadedBy != null ? uploadedBy : PricingConstants.DEFAULT_USER;
        uploadRateLimiter.checkAllowed(user);
        PricingFile saved = fileIngestionService.ingestFile(file, fileType, month, year, user);
        return pricingFileMapper.toDto(saved);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete pricing file by ID")
    @ApiResponse(responseCode = "204", description = "File deleted successfully")
    @ApiResponse(responseCode = "404", description = "File not found")
    @ApiResponse(responseCode = "403", description = "Forbidden - requires ADMIN role")
    public void deleteFile(@PathVariable UUID id) {
        fileIngestionService.deleteFile(id);
    }
}
