package com.pricing.ingestion.repository;

import com.pricing.ingestion.entity.FileType;
import com.pricing.ingestion.entity.PricingFile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PricingFileRepository extends JpaRepository<PricingFile, UUID> {

    Page<PricingFile> findByType(FileType type, Pageable pageable);
}
