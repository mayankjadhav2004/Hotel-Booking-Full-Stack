package com.hotelbooking.api.controller;

import com.hotelbooking.api.dto.BookingRequest;
import com.hotelbooking.api.dto.BookingResponse;
import com.hotelbooking.api.security.AppUserPrincipal;
import com.hotelbooking.api.service.BookingService;
import jakarta.validation.Valid;
import java.util.List;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingService bookings;

    public BookingController(BookingService bookings) { this.bookings = bookings; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse create(@AuthenticationPrincipal AppUserPrincipal user,
                                  @Valid @RequestBody BookingRequest request) {
        return bookings.create(user, request);
    }

    @GetMapping("/availability")
    public boolean checkAvailability(@RequestParam Long roomId,
                                     @RequestParam(name = "checkInDateTime") LocalDateTime checkInDateTime,
                                     @RequestParam(name = "checkOutDateTime") LocalDateTime checkOutDateTime) {
        return bookings.checkAvailability(roomId, checkInDateTime, checkOutDateTime);
    }

    @GetMapping("/my")
    public List<BookingResponse> list(@AuthenticationPrincipal AppUserPrincipal user) {
        return bookings.list(user);
    }

    @GetMapping("/{id}")
    public BookingResponse get(@AuthenticationPrincipal AppUserPrincipal user, @PathVariable Long id) {
        return bookings.get(user, id);
    }

    @PatchMapping("/{id}/cancel")
    public BookingResponse cancel(@AuthenticationPrincipal AppUserPrincipal user, @PathVariable Long id) {
        return bookings.cancel(user, id);
    }
}
