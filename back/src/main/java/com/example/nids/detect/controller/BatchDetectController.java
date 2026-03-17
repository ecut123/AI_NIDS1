package com.example.nids.detect.controller;

import com.example.nids.common.dto.ApiResult;
import com.example.nids.detect.service.BatchDetectService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/batch")
public class BatchDetectController {

    private final BatchDetectService batchDetectService;

    public BatchDetectController(BatchDetectService batchDetectService) {
        this.batchDetectService = batchDetectService;
    }

    @PostMapping("/upload")
    public ApiResult<?> upload(@RequestParam("file") MultipartFile file) {
        return ApiResult.success(batchDetectService.handleCsv(file));
    }
}
