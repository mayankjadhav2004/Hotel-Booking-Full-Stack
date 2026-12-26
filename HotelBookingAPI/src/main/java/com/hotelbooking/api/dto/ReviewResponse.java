package com.hotelbooking.api.dto;

import java.time.Instant;

public record ReviewResponse(Long id, Long hotelId, Long userId, String userName,
                             int rating, String comment, Instant createdAt) {}
