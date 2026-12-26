package com.hotelbooking.api.dto;

import java.math.BigDecimal;

public record RoomResponse(Long id, Long hotelId, String hotelName, Long roomTypeId,
                           String roomType, String roomNumber, BigDecimal pricePerNight, int capacity,
                           boolean available) {}
