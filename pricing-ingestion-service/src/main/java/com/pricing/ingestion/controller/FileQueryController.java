package com.pricing.ingestion.controller;

import com.pricing.common.dto.FileMetadataDTO;
import com.pricing.common.exception.ResourceNotFoundException;
import com.pricing.ingestion.entity.PricingFile;
import com.pricing.ingestion.repository.PricingFileRepository;
import com.pricing.ingestion.service.PricingFileMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
@Tag(name = "Files", description = "Pricing file query APIs")
public class FileQueryController {

    private final PricingFileRepository pricingFileRepository;
    private final PricingFileMapper pricingFileMapper;

    @GetMapping("/{id}")
    @Operation(summary = "Get file metadata by ID")
    @ApiResponse(responseCode = "200", description = "File metadata returned")
    @ApiResponse(responseCode = "404", description = "File not found")
    public FileMetadataDTO getById(@PathVariable UUID id) {
        PricingFile file = pricingFileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("File not found: " + id));
        return pricingFileMapper.toDto(file);
    }

    @GetMapping
    @Operation(summary = "List uploaded files with pagination")
    public Page<FileMetadataDTO> list(@PageableDefault(size = 20) Pageable pageable) {
        return pricingFileRepository.findAll(pageable).map(pricingFileMapper::toDto);
    }
}
