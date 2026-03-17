package com.example.nids.blacklist.controller;

import com.example.nids.common.dto.ApiResult;
import com.example.nids.blacklist.service.BlacklistService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/blacklist")
public class BlacklistController {

    private final BlacklistService blacklistService;

    public BlacklistController(BlacklistService blacklistService) {
        this.blacklistService = blacklistService;
    }

    @GetMapping("/list")
    public ApiResult<?> list() {
        return ApiResult.success(blacklistService.list());
    }

    @PostMapping("/add")
    public ApiResult<?> add(@RequestBody Map<String, String> body) {
        blacklistService.add(body);
        return ApiResult.success("ok");
    }

    @DeleteMapping("/{id}")
    public ApiResult<?> delete(@PathVariable Long id) {
        blacklistService.delete(id);
        return ApiResult.success("ok");
    }
}
