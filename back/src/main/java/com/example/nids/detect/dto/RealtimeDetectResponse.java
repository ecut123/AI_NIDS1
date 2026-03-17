package com.example.nids.detect.dto;

import java.util.Map;

public class RealtimeDetectResponse {
    private String streamId;
    private String scenario;
    private Integer packetCount;
    private Map<String, Object> extractedFeatures;
    private PredictResponse detectResult;

    public String getStreamId() {
        return streamId;
    }

    public void setStreamId(String streamId) {
        this.streamId = streamId;
    }

    public String getScenario() {
        return scenario;
    }

    public void setScenario(String scenario) {
        this.scenario = scenario;
    }

    public Integer getPacketCount() {
        return packetCount;
    }

    public void setPacketCount(Integer packetCount) {
        this.packetCount = packetCount;
    }

    public Map<String, Object> getExtractedFeatures() {
        return extractedFeatures;
    }

    public void setExtractedFeatures(Map<String, Object> extractedFeatures) {
        this.extractedFeatures = extractedFeatures;
    }

    public PredictResponse getDetectResult() {
        return detectResult;
    }

    public void setDetectResult(PredictResponse detectResult) {
        this.detectResult = detectResult;
    }
}
