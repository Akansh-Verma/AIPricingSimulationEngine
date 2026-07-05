package com.pricing.ingestion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "scenario_snapshots")
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"deltaJSON", "baselineFile", "currentFile"})
public class ScenarioSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "baseline_file_id")
    private PricingFile baselineFile;

    @ManyToOne
    @JoinColumn(name = "current_file_id")
    private PricingFile currentFile;

    @Column(columnDefinition = "TEXT")
    private String deltaJSON;

    private Long newRowCount;
    private Long changedRowCount;
    private Long removedRowCount;
    private LocalDateTime createdAt;
    private String createdBy;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
