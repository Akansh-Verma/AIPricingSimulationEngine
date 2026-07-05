package com.pricing.ingestion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "pricing_files")
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"parseMetadata", "storedContent"})
public class PricingFile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    private String fileName;

    @Enumerated(EnumType.STRING)
    private FileType type;

    @Column(name = "period_month")
    private Integer month;

    @Column(name = "period_year")
    private Integer year;
    private Long rowCount;
    private String uploadedBy;
    private LocalDateTime uploadedAt;

    @Enumerated(EnumType.STRING)
    private FileStatus status;

    private String errorMessage;

    @Column(columnDefinition = "TEXT")
    private String parseMetadata;

    @Column(columnDefinition = "TEXT")
    private String storedContent;

    @PrePersist
    void onCreate() {
        if (uploadedAt == null) {
            uploadedAt = LocalDateTime.now();
        }
    }
}
