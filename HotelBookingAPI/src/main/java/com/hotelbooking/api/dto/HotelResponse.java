package com.hotelbooking.api.dto;

import java.time.Instant;

public record HotelResponse(Long id, String name, String description, String location, String address,
                            Double rating, Instant createdAt, Instant updatedAt) {}
