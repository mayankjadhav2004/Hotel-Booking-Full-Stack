package com.hotelbooking.api.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record BookingRequest(
        @NotNull Long roomId,
        @NotNull LocalDateTime checkInDateTime,
        @NotNull LocalDateTime checkOutDateTime) {}
