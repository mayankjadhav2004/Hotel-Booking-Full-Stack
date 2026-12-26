package com.hotelbooking.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PaymentRequest(
        @NotNull Long bookingId,
        @NotBlank @Size(max = 40) String paymentMethod) {}
