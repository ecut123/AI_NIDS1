package com.example.nids.alert.controller;

import com.example.nids.alert.service.AlertService;
import com.example.nids.common.dto.ApiResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping("/list")
    public ApiResult<?> list() {
        return ApiResult.success(alertService.listAlerts());
    }
}
