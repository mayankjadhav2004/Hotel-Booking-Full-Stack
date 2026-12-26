package com.hotelbooking.api.service;

import com.hotelbooking.api.dto.UserProfileRequest;
import com.hotelbooking.api.dto.UserResponse;

public interface UserProfileService {
    UserResponse get(Long userId);
    UserResponse update(Long userId, UserProfileRequest request);
}
