package com.example.nids.auth.controller;

import com.example.nids.common.dto.ApiResult;
import com.example.nids.auth.dto.LoginRequest;
import com.example.nids.auth.service.AuthService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResult<?> login(@RequestBody LoginRequest request) {
        return ApiResult.success(authService.login(request));
    }
}
