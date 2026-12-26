package com.hotelbooking.api.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record HotelRequest(
        @NotBlank @Size(max = 160) String name,
        @Size(max = 2000) String description,
        @NotBlank @Size(max = 120) String location,
        @NotBlank @Size(max = 255) String address,
        @DecimalMin("0.0") @DecimalMax("5.0") Double rating) {}
