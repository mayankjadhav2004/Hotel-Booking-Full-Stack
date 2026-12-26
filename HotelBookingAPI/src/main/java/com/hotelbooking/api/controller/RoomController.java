package com.hotelbooking.api.controller;

import com.hotelbooking.api.dto.RoomRequest;
import com.hotelbooking.api.dto.RoomResponse;
import com.hotelbooking.api.service.RoomService;
import jakarta.validation.Valid;
import java.util.List;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
public class RoomController {
    private final RoomService rooms;

    public RoomController(RoomService rooms) { this.rooms = rooms; }

    @GetMapping("/api/rooms")
    public List<RoomResponse> list(@RequestParam(required = false) Long hotelId,
                                   @RequestParam(required = false) Long roomTypeId,
                                   @RequestParam(name = "checkInDateTime", required = false)
                                   LocalDateTime checkInDateTime,
                                   @RequestParam(name = "checkOutDateTime", required = false)
                                   LocalDateTime checkOutDateTime) {
        return rooms.list(hotelId, roomTypeId, checkInDateTime, checkOutDateTime);
    }

    @GetMapping("/api/rooms/{id}")
    public RoomResponse get(@PathVariable Long id) { return rooms.get(id); }

    @GetMapping("/api/hotels/{hotelId}/rooms")
    public List<RoomResponse> byHotel(@PathVariable Long hotelId,
                                      @RequestParam(required = false) Long roomTypeId,
                                      @RequestParam(name = "checkInDateTime", required = false)
                                      LocalDateTime checkInDateTime,
                                      @RequestParam(name = "checkOutDateTime", required = false)
                                      LocalDateTime checkOutDateTime) {
        return rooms.list(hotelId, roomTypeId, checkInDateTime, checkOutDateTime);
    }

    @GetMapping("/api/room-types/{roomTypeId}/rooms")
    public List<RoomResponse> byRoomType(@PathVariable Long roomTypeId,
                                         @RequestParam(required = false) Long hotelId,
                                         @RequestParam(name = "checkInDateTime", required = false)
                                         LocalDateTime checkInDateTime,
                                         @RequestParam(name = "checkOutDateTime", required = false)
                                         LocalDateTime checkOutDateTime) {
        return rooms.list(hotelId, roomTypeId, checkInDateTime, checkOutDateTime);
    }

    @PostMapping("/api/hotels/{hotelId}/rooms")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public RoomResponse create(@PathVariable Long hotelId, @Valid @RequestBody RoomRequest request) {
        return rooms.create(hotelId, request);
    }

    @PutMapping("/api/rooms/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public RoomResponse update(@PathVariable Long id, @Valid @RequestBody RoomRequest request) {
        return rooms.update(id, request);
    }

    @DeleteMapping("/api/rooms/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) { rooms.delete(id); }
}
