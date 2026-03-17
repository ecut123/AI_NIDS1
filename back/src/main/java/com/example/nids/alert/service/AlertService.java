package com.example.nids.alert.service;

import com.example.nids.alert.entity.AlertRecord;
import com.example.nids.alert.repository.AlertRecordRepository;
import com.example.nids.alert.ws.AlertWebSocketHandler;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AlertService {

    private final AlertRecordRepository alertRecordRepository;
    private final AlertWebSocketHandler alertWebSocketHandler;

    public AlertService(AlertRecordRepository alertRecordRepository,
                        AlertWebSocketHandler alertWebSocketHandler) {
        this.alertRecordRepository = alertRecordRepository;
        this.alertWebSocketHandler = alertWebSocketHandler;
    }

    public List<AlertRecord> listAlerts() {
        return alertRecordRepository.findAll();
    }

    public AlertRecord createAlert(String srcIp, String alertType, String riskLevel, String content) {
        AlertRecord alert = new AlertRecord();
        alert.setSrcIp(srcIp);
        alert.setAlertType(alertType);
        alert.setRiskLevel(riskLevel);
        alert.setContent(content);
        alert.setCreateTime(LocalDateTime.now());
        return alertRecordRepository.save(alert);
    }

    public void pushAlert(AlertRecord alert) {
        String pushMessage = String.format(
                "{\"srcIp\":\"%s\",\"alertType\":\"%s\",\"riskLevel\":\"%s\",\"content\":\"%s\"}",
                alert.getSrcIp(),
                alert.getAlertType(),
                alert.getRiskLevel(),
                alert.getContent()
        );
        alertWebSocketHandler.broadcast(pushMessage);
    }

    public void createAndPushIfNeeded(String srcIp,
                                      String label,
                                      String attackType,
                                      String riskLevel,
                                      boolean blacklisted) {
        boolean shouldAlert = "ATTACK".equals(label) || blacklisted;
        if (!shouldAlert) {
            return;
        }

        String alertType = blacklisted ? "BLACKLIST_HIT" : attackType;
        String finalRiskLevel = blacklisted ? "CRITICAL" : riskLevel;
        String content = blacklisted
                ? "Detected access from blacklisted IP"
                : "Detected suspicious traffic: " + attackType;

        AlertRecord alert = createAlert(srcIp, alertType, finalRiskLevel, content);
        pushAlert(alert);
    }
}
