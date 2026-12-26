package com.hotelbooking.api.controller;

import com.hotelbooking.api.dto.UserProfileRequest;
import com.hotelbooking.api.dto.UserResponse;
import com.hotelbooking.api.security.AppUserPrincipal;
import com.hotelbooking.api.service.UserProfileService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/me")
public class UserProfileController {
    private final UserProfileService profiles;

    public UserProfileController(UserProfileService profiles) {
        this.profiles = profiles;
    }

    @GetMapping
    public UserResponse get(@AuthenticationPrincipal AppUserPrincipal principal) {
        return profiles.get(principal.getId());
    }

    @PutMapping
    public UserResponse update(@AuthenticationPrincipal AppUserPrincipal principal,
                               @Valid @RequestBody UserProfileRequest request) {
        return profiles.update(principal.getId(), request);
    }
}
