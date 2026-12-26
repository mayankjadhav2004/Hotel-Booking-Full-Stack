package com.hotelbooking.api.dto;

import com.hotelbooking.api.enums.PaymentStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PaymentStatusRequest(@NotNull PaymentStatus paymentStatus,
                                   @Size(max = 120) String transactionId) {}
