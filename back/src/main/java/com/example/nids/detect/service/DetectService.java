package com.example.nids.detect.service;

import com.example.nids.alert.service.AlertService;
import com.example.nids.blacklist.service.BlacklistService;
import com.example.nids.detect.dto.PredictRequest;
import com.example.nids.detect.dto.PredictResponse;
import com.example.nids.detect.dto.RealtimeDetectRequest;
import com.example.nids.detect.dto.RealtimeDetectResponse;
import com.example.nids.detect.entity.TrafficRecord;
import com.example.nids.detect.repository.TrafficRecordRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class DetectService {

    private final WebClient predictClient;
    private final WebClient batchClient;
    private final WebClient healthClient;
    private final TrafficRecordRepository trafficRecordRepository;
    private final BlacklistService blacklistService;
    private final AlertService alertService;
    private final RealtimeFeatureService realtimeFeatureService;

    public DetectService(
            @Value("${ai.service.predict-url}") String predictUrl,
            @Value("${ai.service.batch-url}") String batchUrl,
            @Value("${ai.service.health-url}") String healthUrl,
            TrafficRecordRepository trafficRecordRepository,
            BlacklistService blacklistService,
            AlertService alertService,
            RealtimeFeatureService realtimeFeatureService
    ) {
        this.predictClient = WebClient.builder().baseUrl(predictUrl).build();
        this.batchClient = WebClient.builder().baseUrl(batchUrl).build();
        this.healthClient = WebClient.builder().baseUrl(healthUrl).build();
        this.trafficRecordRepository = trafficRecordRepository;
        this.blacklistService = blacklistService;
        this.alertService = alertService;
        this.realtimeFeatureService = realtimeFeatureService;
    }

    public PredictResponse run(PredictRequest request) {
        Map<String, Object> result = predictClient.post()
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                .block();

        if (result == null) {
            throw new RuntimeException("AI service no response");
        }

        PredictResponse response = new PredictResponse();
        response.setPrediction(((Number) result.get("prediction")).intValue());
        response.setLabel((String) result.get("label"));
        response.setAttackType((String) result.get("attackType"));
        response.setProbability(Double.parseDouble(result.get("probability").toString()));
        response.setRiskLevel((String) result.get("riskLevel"));
        response.setMessage((String) result.get("message"));

        String srcIp = String.valueOf(request.getFeatures().getOrDefault("src_ip", "unknown"));
        boolean blacklisted = blacklistService.isBlacklisted(srcIp);
        response.setBlacklisted(blacklisted);

        TrafficRecord record = new TrafficRecord();
        record.setSrcIp(srcIp);
        record.setLabel(response.getLabel());
        record.setAttackType(response.getAttackType());
        record.setProbability(response.getProbability());
        record.setRiskLevel(response.getRiskLevel());
        record.setCreateTime(LocalDateTime.now());
        trafficRecordRepository.save(record);

        alertService.createAndPushIfNeeded(
                srcIp,
                response.getLabel(),
                response.getAttackType(),
                response.getRiskLevel(),
                blacklisted
        );

        return response;
    }

    public Map<String, Object> records(int page, int size) {
        var pager = PageRequest.of(page - 1, size);
        var data = trafficRecordRepository.findAll(pager);

        Map<String, Object> map = new HashMap<>();
        map.put("records", data.getContent());
        map.put("total", data.getTotalElements());
        return map;
    }

    public RealtimeDetectResponse runRealtime(RealtimeDetectRequest request) {
        PredictRequest predictRequest = realtimeFeatureService.buildPredictRequest(request);
        PredictResponse detectResult = run(predictRequest);

        RealtimeDetectResponse response = new RealtimeDetectResponse();
        response.setStreamId(request.getStreamId());
        response.setScenario(request.getScenario());
        response.setPacketCount(request.getPackets() == null ? 0 : request.getPackets().size());
        response.setExtractedFeatures(predictRequest.getFeatures());
        response.setDetectResult(detectResult);
        return response;
    }

    public Map<String, Object> health() {
        Map<String, Object> health = healthClient.get()
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                .block();

        if (health == null) {
            throw new RuntimeException("AI service unavailable");
        }

        return health;
    }

    public Map<String, Object> batchDetect(MultipartFile file) {
        LinkedMultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", file.getResource());

        Map<String, Object> result = batchClient.post()
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                .block();

        if (result == null) {
            throw new RuntimeException("Batch detect failed");
        }

        return result;
    }
}
