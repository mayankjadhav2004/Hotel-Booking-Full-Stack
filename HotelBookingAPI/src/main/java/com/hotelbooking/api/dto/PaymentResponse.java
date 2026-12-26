package com.hotelbooking.api.dto;

import com.hotelbooking.api.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(Long id, Long bookingId, BigDecimal amount, String paymentMethod,
                              PaymentStatus paymentStatus, String transactionId, Instant createdAt) {}
