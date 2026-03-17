package com.example.nids.detect.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Service
public class BatchDetectService {

    private final DetectService detectService;

    public BatchDetectService(DetectService detectService) {
        this.detectService = detectService;
    }

    public Map<String, Object> handleCsv(MultipartFile file) {
        return detectService.batchDetect(file);
    }
}
