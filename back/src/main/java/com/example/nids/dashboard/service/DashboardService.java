package com.example.nids.dashboard.service;

import com.example.nids.alert.entity.AlertRecord;
import com.example.nids.alert.repository.AlertRecordRepository;
import com.example.nids.blacklist.service.BlacklistService;
import com.example.nids.detect.entity.TrafficRecord;
import com.example.nids.detect.repository.TrafficRecordRepository;
import com.example.nids.detect.service.DetectService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final TrafficRecordRepository trafficRecordRepository;
    private final AlertRecordRepository alertRecordRepository;
    private final BlacklistService blacklistService;
    private final DetectService detectService;

    public DashboardService(TrafficRecordRepository trafficRecordRepository,
                            AlertRecordRepository alertRecordRepository,
                            BlacklistService blacklistService,
                            DetectService detectService) {
        this.trafficRecordRepository = trafficRecordRepository;
        this.alertRecordRepository = alertRecordRepository;
        this.blacklistService = blacklistService;
        this.detectService = detectService;
    }

    public Map<String, Object> summary() {
        List<TrafficRecord> records = trafficRecordRepository.findAll();
        List<AlertRecord> alerts = alertRecordRepository.findAll();

        long total = records.size();
        long attack = records.stream().filter(r -> "ATTACK".equals(r.getLabel())).count();
        long benign = records.stream().filter(r -> "BENIGN".equals(r.getLabel())).count();
        long highRisk = records.stream().filter(r -> "HIGH".equals(r.getRiskLevel()) || "CRITICAL".equals(r.getRiskLevel())).count();

        List<String> trendDates = new ArrayList<>();
        List<Integer> trendValues = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            trendDates.add(date.toString());
            int count = (int) records.stream()
                    .filter(r -> r.getCreateTime() != null && r.getCreateTime().toLocalDate().equals(date) && "ATTACK".equals(r.getLabel()))
                    .count();
            trendValues.add(count);
        }

        String aiHealth = "UP";
        try {
            detectService.health();
        } catch (Exception e) {
            aiHealth = "DOWN";
        }

        String latestAttackIp = records.stream()
                .filter(r -> "ATTACK".equals(r.getLabel()))
                .reduce((first, second) -> second)
                .map(TrafficRecord::getSrcIp)
                .orElse("-");

        Map<String, Object> map = new HashMap<>();
        map.put("total", total);
        map.put("attack", attack);
        map.put("benign", benign);
        map.put("alerts", alerts.size());
        map.put("aiHealth", aiHealth);
        map.put("highRiskRate", total == 0 ? 0 : (int) (highRisk * 100 / total));
        map.put("latestAttackIp", latestAttackIp);
        map.put("blacklistCount", blacklistService.count());
        map.put("trendDates", trendDates);
        map.put("trendValues", trendValues);
        return map;
    }
}