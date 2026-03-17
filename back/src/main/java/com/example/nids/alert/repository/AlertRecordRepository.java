package com.example.nids.alert.repository;

import com.example.nids.alert.entity.AlertRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertRecordRepository extends JpaRepository<AlertRecord, Long> {
}
