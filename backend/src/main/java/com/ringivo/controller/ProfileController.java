package com.ringivo.controller;

import com.ringivo.dto.UserProfileResponse;
import com.ringivo.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {
    private final AuthService authService;

    @GetMapping
    public UserProfileResponse profile() {
        return authService.profile();
    }
}
