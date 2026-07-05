package com.pricing.ingestion.repository;

import com.pricing.ingestion.entity.ScenarioSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ScenarioSnapshotRepository extends JpaRepository<ScenarioSnapshot, UUID> {
}
