package com.hotelbooking.api.dto;

import com.hotelbooking.api.enums.BookingStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

public record BookingResponse(Long id, Long userId, Long roomId, String hotelName, String roomNumber,
                              LocalDateTime checkInDateTime, LocalDateTime checkOutDateTime, BigDecimal totalAmount,
                              BookingStatus bookingStatus, Instant createdAt, Instant updatedAt) {}
