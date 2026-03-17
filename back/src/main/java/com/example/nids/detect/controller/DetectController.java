package com.example.nids.detect.controller;

import com.example.nids.common.dto.ApiResult;
import com.example.nids.detect.dto.PredictRequest;
import com.example.nids.detect.dto.RealtimeDetectRequest;
import com.example.nids.detect.dto.RealtimeTaskStartRequest;
import com.example.nids.detect.service.DetectService;
import com.example.nids.detect.service.RealtimeDetectTaskService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/detect")
public class DetectController {

    private final DetectService detectService;
    private final RealtimeDetectTaskService realtimeDetectTaskService;

    public DetectController(DetectService detectService, RealtimeDetectTaskService realtimeDetectTaskService) {
        this.detectService = detectService;
        this.realtimeDetectTaskService = realtimeDetectTaskService;
    }

    @PostMapping("/run")
    public ApiResult<?> run(@RequestBody PredictRequest request) {
        return ApiResult.success(detectService.run(request));
    }

    @PostMapping("/realtime/run")
    public ApiResult<?> runRealtime(@RequestBody RealtimeDetectRequest request) {
        return ApiResult.success(detectService.runRealtime(request));
    }

    @PostMapping("/realtime/start")
    public ApiResult<?> startRealtime(@RequestBody RealtimeTaskStartRequest request) {
        return ApiResult.success(realtimeDetectTaskService.start(request));
    }

    @PostMapping("/realtime/stop")
    public ApiResult<?> stopRealtime(@RequestParam String streamId) {
        return ApiResult.success(realtimeDetectTaskService.stop(streamId));
    }

    @GetMapping("/realtime/status")
    public ApiResult<?> realtimeStatus(@RequestParam String streamId) {
        return ApiResult.success(realtimeDetectTaskService.status(streamId));
    }

    @GetMapping("/records")
    public ApiResult<?> records(@RequestParam(defaultValue = "1") int page,
                                @RequestParam(defaultValue = "10") int size) {
        return ApiResult.success(detectService.records(page, size));
    }

    @GetMapping("/health")
    public ApiResult<?> health() {
        return ApiResult.success(detectService.health());
    }
}
