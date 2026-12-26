package com.hotelbooking.api.service.impl;

import com.hotelbooking.api.dto.UserProfileRequest;
import com.hotelbooking.api.dto.UserResponse;
import com.hotelbooking.api.entity.User;
import com.hotelbooking.api.exception.ConflictException;
import com.hotelbooking.api.exception.ResourceNotFoundException;
import com.hotelbooking.api.repository.UserRepository;
import com.hotelbooking.api.service.UserProfileService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserProfileServiceImpl implements UserProfileService {
    private final UserRepository users;

    public UserProfileServiceImpl(UserRepository users) {
        this.users = users;
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse get(Long userId) {
        return toResponse(findUser(userId));
    }

    @Override
    @Transactional
    public UserResponse update(Long userId, UserProfileRequest request) {
        User user = findUser(userId);
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCaseAndIdNot(email, userId)) {
            throw new ConflictException("An account with this email already exists");
        }
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPhoneNumber(request.phoneNumber() == null ? null : request.phoneNumber().trim());
        return toResponse(user);
    }

    private User findUser(Long id) {
        return users.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getPhoneNumber(),
                user.getRole(), user.getCreatedAt());
    }
}
