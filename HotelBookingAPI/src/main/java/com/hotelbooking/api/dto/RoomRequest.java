package com.hotelbooking.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record RoomRequest(
        @NotNull Long roomTypeId,
        @NotBlank @Size(max = 30) String roomNumber,
        @NotNull @DecimalMin(value = "0.01") @Digits(integer = 10, fraction = 2) BigDecimal pricePerNight,
        @Min(1) int capacity,
        Boolean available) {}
