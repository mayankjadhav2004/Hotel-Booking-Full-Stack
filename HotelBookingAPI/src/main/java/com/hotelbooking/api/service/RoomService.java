package com.hotelbooking.api.service;

import com.hotelbooking.api.dto.RoomRequest;
import com.hotelbooking.api.dto.RoomResponse;
import java.util.List;
import java.time.LocalDateTime;

public interface RoomService {
    List<RoomResponse> list(Long hotelId, Long roomTypeId,
                            LocalDateTime checkInDateTime, LocalDateTime checkOutDateTime);
    RoomResponse get(Long id);
    RoomResponse create(Long hotelId, RoomRequest request);
    RoomResponse update(Long id, RoomRequest request);
    void delete(Long id);
}
