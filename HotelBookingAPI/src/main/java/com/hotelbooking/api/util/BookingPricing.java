package com.hotelbooking.api.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public final class BookingPricing {
    private BookingPricing() {}

    public static BigDecimal total(BigDecimal nightlyRate, LocalDateTime checkInDateTime,
                                   LocalDateTime checkOutDateTime) {
        long nights = Math.max(1,
                ChronoUnit.DAYS.between(checkInDateTime.toLocalDate(), checkOutDateTime.toLocalDate()));
        return nightlyRate.multiply(BigDecimal.valueOf(nights)).setScale(2, RoundingMode.HALF_UP);
    }
}
