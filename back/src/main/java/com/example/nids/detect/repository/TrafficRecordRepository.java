package com.example.nids.detect.repository;

import com.example.nids.detect.entity.TrafficRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrafficRecordRepository extends JpaRepository<TrafficRecord, Long> {
    long countByLabel(String label);
    long countByRiskLevel(String riskLevel);
}
