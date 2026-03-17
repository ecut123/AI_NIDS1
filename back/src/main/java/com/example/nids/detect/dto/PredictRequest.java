package com.example.nids.detect.dto;

import java.util.Map;

public class PredictRequest {
    private Map<String, Object> features;

    public Map<String, Object> getFeatures() { return features; }
    public void setFeatures(Map<String, Object> features) { this.features = features; }
}
